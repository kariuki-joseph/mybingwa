package com.example.bingwahybrid.domain.services

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.telephony.TelephonyManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.ListenableWorker.Result
import com.example.bingwahybrid.R
import com.example.bingwahybrid.data.di.WorkerEntryPoint
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.enums.OfferType
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.usecase.FormatUssdUseCase
import com.example.bingwahybrid.domain.usecase.GetTransactionUseCase
import com.example.bingwahybrid.domain.usecase.IncrementAgentCommissionUseCase
import com.example.bingwahybrid.domain.usecase.SendAutoReplyMessageUseCase
import com.example.bingwahybrid.domain.usecase.SubscriptionIdFetcherUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionFieldsUseCase
import com.example.bingwahybrid.domain.utils.CustomUssdResponseCallback
import com.example.bingwahybrid.domain.utils.isAlreadyRecommendedResponse
import com.example.bingwahybrid.domain.utils.isInsufficientAirtimeResponse
import com.example.bingwahybrid.domain.utils.isOutOfServiceResponse
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.future.await
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.concurrent.CompletableFuture
import java.util.concurrent.PriorityBlockingQueue

private const val TAG = "UssdDialerService"
private const val CHANNEL_ID = "BINGWA_HYBRID_DIALER_SERVICE"
private const val NOTIFICATION_ID = 2

class UssdDialerService : Service() {

    private lateinit var transactionRepository: TransactionRepository
    private lateinit var prefsRepository: PrefsRepository
    private lateinit var getTransactionUseCase: GetTransactionUseCase
    private lateinit var updateTransactionFieldsUseCase: UpdateTransactionFieldsUseCase
    private lateinit var incrementAgentCommissionUseCase: IncrementAgentCommissionUseCase
    private lateinit var sendAutoReplyMessageUseCase: SendAutoReplyMessageUseCase
    private lateinit var transactionQueue: PriorityBlockingQueue<Transaction>
    private lateinit var subscriptionIdFetcher: SubscriptionIdFetcherUseCase
    private lateinit var formatUssdUseCase: FormatUssdUseCase

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val mutex = Mutex()
    private var isProcessingQueue = false
    private var lastProcessedTransactionTime: Long? = null

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "UssdDialer Service Created")

        val entryPoint =
            EntryPointAccessors.fromApplication(applicationContext, WorkerEntryPoint::class.java)
        transactionRepository = entryPoint.transactionRepository()
        prefsRepository = entryPoint.prefsRepository()
        getTransactionUseCase = entryPoint.getTransactionUseCase()
        updateTransactionFieldsUseCase = entryPoint.getUpdateTransactionReposeUseCase()
        incrementAgentCommissionUseCase = entryPoint.incrementAgentCommissionUseCase()
        sendAutoReplyMessageUseCase = entryPoint.sendAutoReplyMessageUseCase()
        transactionQueue = entryPoint.transactionRepository().transactionQueue
        subscriptionIdFetcher = entryPoint.subscriptionIdFetcherUseCase()
        formatUssdUseCase = entryPoint.formatUssdUseCase()

        createNotificationChannel()
        processQueue()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Bingwa Hybrid Dialer Service",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(channel)
    }

    private fun showNotification(title: String, content: String, time: Long? = null) {
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setWhen(time ?: System.currentTimeMillis())
            .setShowWhen(true)
            .setSmallIcon(R.drawable.logo)
            .build()
        startForeground(NOTIFICATION_ID, notification)
    }

    private fun processQueue() {
        if (isProcessingQueue) return
        isProcessingQueue = true

        serviceScope.launch {
            while (true) {
                val transaction = transactionQueue.poll()
                if (transaction != null) {
                    mutex.withLock {
                        showNotification("Processing", "Processing transaction")
                        processTransaction(transaction)
                        lastProcessedTransactionTime = System.currentTimeMillis()
                    }
                } else {

                    showNotification(
                        "StandBy Mode",
                        "All transactions have been processed",
                        time = lastProcessedTransactionTime
                    )
                    delay(900) // Prevents busy looping
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun processTransaction(transaction: Transaction) {
        val subscriptionId = subscriptionIdFetcher.getUssdSubscriptionId()
        val maxRetryCount = 7
        val maxRetryCountSms = 2

        if (transaction.offer?.type == OfferType.SMS && transaction.retries >= maxRetryCountSms) {
            updateTransactionFieldsUseCase(
                transaction.id,
                responseMessage =
                "Failed: Max retries of ${transaction.retries} reached",
                transactionStatus = TransactionStatus.FAILED
            )
            transactionRepository.resetRetriesForTransactionId(transaction.id)
            return
        }

        if (transaction.retries >= maxRetryCount) {
            updateTransactionFieldsUseCase(
                transaction.id,
                responseMessage =
                "Failed: Max retries of ${transaction.retries} reached",
                transactionStatus = TransactionStatus.FAILED
            )
            transactionRepository.resetRetriesForTransactionId(transaction.id)
            return
        }

        try {
            transactionRepository.incrementRetriesForTransaction(transaction.id)
            val ussdCode = formatUssdUseCase(
                transaction.offer?.ussdCode ?: "",
                transaction.customer.phone,
                transaction.amount
            )
            Log.d(TAG, "Dialing USSD: $ussdCode via SIM $subscriptionId")
            updateTransactionFieldsUseCase(
                transaction.id,
                transactionStatus = TransactionStatus.PROCESSING
            )

            updatedUssdService(transaction, ussdCode, subscriptionId).await()
        } catch (throwable: Throwable) {
            Log.e(TAG, "USSD Error", throwable)
            updateTransactionFieldsUseCase(
                transaction.id,
                transactionStatus = TransactionStatus.FAILED
            )
        }
    }

    @SuppressLint("MissingPermission", "NewApi")
    private fun updatedUssdService(
        transaction: Transaction,
        ussdCode: String,
        subscriptionId: Int,
    ): CompletableFuture<Result> {
        val res = CompletableFuture<Result>()
        val tm = applicationContext.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        val simManager: TelephonyManager = tm.createForSubscriptionId(subscriptionId)
        val callback = CustomUssdResponseCallback(transaction,
            onSuccess = { trans, response ->
                onUssdSuccess(trans, response)
                res.complete(Result.success())
            },
            onFailure = { trans, failureCode, response ->
                if (isInsufficientAirtimeResponse(response)) {
                    onUssdFailure(trans, failureCode, response)
                    res.complete(Result.failure())
                    return@CustomUssdResponseCallback
                }

                CoroutineScope(Dispatchers.IO).launch {
                    val shouldRetryOutOfService = shouldRetryServiceUnavailable(response)
                    val shouldRetryData = shouldRetryDataOffer(trans, response)

                    when {
                        shouldRetryOutOfService -> {
                            Log.d(TAG, "Offer Failed Out Of Service. Adding back to queue...")
                            retryTransaction(transaction)
                            res.complete(Result.success())
                        }

                        shouldRetryData -> {
                            Log.d(TAG, "Data Offer failed, adding back to queue...")
                            retryTransaction(transaction)
                            res.complete(Result.success())
                        }

                        else -> {
                            onUssdFailure(trans, failureCode, response)
                            res.complete(Result.failure())
                        }
                    }
                }
            })

        simManager.sendUssdRequest(ussdCode, callback, Handler(Looper.getMainLooper()))
        return res
    }

    private fun onUssdSuccess(transaction: Transaction, response: String) {
        Log.d(TAG, "USSD Success with response : $response")
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateTransactionFieldsUseCase(
                    transaction.id,
                    responseMessage = response,
                    transactionStatus = TransactionStatus.SUCCESS
                )

                sendAutoReplyMessageUseCase(transaction, AutoReplyType.SUCCESS)
                transaction.offer?.let { offer ->
                    if (offer.type == OfferType.DATA) {
                        val currentDate = LocalDate
                            .now()
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                        incrementAgentCommissionUseCase(offer, currentDate)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, e.message, e)
            }
        }
    }

    private fun onUssdFailure(transaction: Transaction, failureCode: Int, response: String) {
        Log.d(TAG, "USSD Failed with code: $failureCode  Response: $response")
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val savedTransaction = getTransactionUseCase(transaction.id)
                if (savedTransaction.status == TransactionStatus.SUCCESS) {
                    return@launch
                }
                updateTransactionFieldsUseCase(
                    transaction.id,
                    responseMessage = response,
                    transactionStatus = TransactionStatus.FAILED
                )

                transactionRepository.resetRetriesForTransactionId(transaction.id)

                if (isAlreadyRecommendedResponse(response)) {
                    sendAutoReplyMessageUseCase(transaction, AutoReplyType.ALREADY_RECOMMENDED)
                } else {
                    sendAutoReplyMessageUseCase(transaction, AutoReplyType.FAILED)
                }
            } catch (e: Exception) {
                Log.e(TAG, e.message, e)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        Log.d(TAG, "Service Destroyed")
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        showNotification("Processing", "Processing transaction")
        processQueue()
        return START_STICKY
    }

    private suspend fun shouldRetryServiceUnavailable(response: String): Boolean {
        return isOutOfServiceResponse(response) &&
                prefsRepository.getSetting(AppSetting.AUTO_RETRY_SERVICE_UNAVAILABLE_RESPONSE)
                    .toBoolean()
    }

    private fun shouldRetryDataOffer(trans: Transaction, response: String): Boolean {
        return !isAlreadyRecommendedResponse(response) && trans.offer?.type == OfferType.DATA
    }

    private fun retryTransaction(transaction: Transaction) {
        transaction.retries++
        transactionQueue.put(transaction)
    }
}
