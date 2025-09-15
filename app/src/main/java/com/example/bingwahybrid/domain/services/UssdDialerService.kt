package com.example.bingwahybrid.domain.services

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.telecom.PhoneAccountHandle
import android.telephony.TelephonyManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import androidx.work.ListenableWorker.Result
import com.example.bingwahybrid.R
import com.example.bingwahybrid.data.di.WorkerEntryPoint
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.enums.OfferSettingKey
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.enums.ProcessingMode
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.enums.UssdSessionState
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.repository.UssdSessionManager
import com.example.bingwahybrid.domain.repository.UssdStepsRepository
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import com.example.bingwahybrid.domain.usecase.FormatUssdUseCase
import com.example.bingwahybrid.domain.usecase.GetTransactionUseCase
import com.example.bingwahybrid.domain.statistics.usecase.IncrementAgentCommissionUseCase
import com.example.bingwahybrid.domain.usecase.RescheduleTransactionUseCase
import com.example.bingwahybrid.domain.usecase.SendAutoReplyMessageUseCase
import com.example.bingwahybrid.domain.usecase.SubscriptionIdFetcherUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import com.example.bingwahybrid.domain.utils.CustomUssdResponseCallback
import com.example.bingwahybrid.domain.utils.UssdUtils
import com.example.bingwahybrid.domain.utils.getTimeAfterMinutes
import com.example.bingwahybrid.domain.utils.isAlreadyRecommendedResponse
import com.example.bingwahybrid.domain.utils.isConnectionProblemResponse
import com.example.bingwahybrid.domain.utils.isOkoaJahaziFailureResponse
import com.example.bingwahybrid.domain.utils.isSQLResponseError
import com.example.bingwahybrid.domain.utils.isServiceUnavailableResponse
import com.example.bingwahybrid.domain.utils.isTryAgainLaterResponse
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.future.await
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.CompletableFuture
import java.util.concurrent.PriorityBlockingQueue

private const val TAG = "UssdDialerService"
private const val CHANNEL_ID = "BINGWA_HYBRID_DIALER_SERVICE"
private const val NOTIFICATION_ID = 2
private const val TRANSACTION_TIMEOUT_MS = 40000L // 40 seconds timeout for transactions

class UssdDialerService : Service() {

    companion object {
        @Volatile
        var isRunning = false
    }

    private lateinit var transactionRepository: TransactionRepository
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var getTransactionUseCase: GetTransactionUseCase
    private lateinit var updateTransactionUseCase: UpdateTransactionUseCase
    private lateinit var incrementAgentCommissionUseCase: IncrementAgentCommissionUseCase
    private lateinit var sendAutoReplyMessageUseCase: SendAutoReplyMessageUseCase
    private lateinit var transactionQueue: PriorityBlockingQueue<Transaction>
    private lateinit var subscriptionIdFetcher: SubscriptionIdFetcherUseCase
    private lateinit var formatUssdUseCase: FormatUssdUseCase
    private lateinit var ussdSessionManager: UssdSessionManager
    private lateinit var ussdStepsRepository: UssdStepsRepository
    private lateinit var rescheduleTransactionUseCase: RescheduleTransactionUseCase
    private lateinit var appControl: AppControl

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val mutex = Mutex()
    private var isProcessingQueue = false
    private var hasShownStandByMode = false
    private var lastProcessedTransactionTime: Long? = null

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        initializeDependencies()
        createNotificationChannel()
        processQueue()
    }

    private fun initializeDependencies() {
        val entryPoint =
            EntryPointAccessors.fromApplication(applicationContext, WorkerEntryPoint::class.java)

        transactionRepository = entryPoint.transactionRepository()
        settingsRepository = entryPoint.settingsRepository()
        getTransactionUseCase = entryPoint.getTransactionUseCase()
        updateTransactionUseCase = entryPoint.getUpdateTransactionUseCase()
        incrementAgentCommissionUseCase = entryPoint.incrementAgentCommissionUseCase()
        sendAutoReplyMessageUseCase = entryPoint.sendAutoReplyMessageUseCase()
        transactionQueue = entryPoint.transactionRepository().transactionQueue
        subscriptionIdFetcher = entryPoint.subscriptionIdFetcherUseCase()
        formatUssdUseCase = entryPoint.formatUssdUseCase()
        ussdSessionManager = entryPoint.ussdSessionManager()
        ussdStepsRepository = entryPoint.ussdStepsRepository()
        rescheduleTransactionUseCase = entryPoint.rescheduleTransactionUseCase()
        appControl = entryPoint.getAppControl()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Bingwa Hybrid Dialer Service",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            enableVibration(false)
            setSound(null, null)
            enableLights(false)
        }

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
            while (isActive) {
                val nextTransaction = transactionQueue.peek()

                if (nextTransaction == null) {
                    if (!hasShownStandByMode) {
                        showNotification(
                            "StandBy Mode",
                            "All transactions have been processed",
                            time = lastProcessedTransactionTime
                        )
                        hasShownStandByMode = true
                    }

                    delay(900)
                    continue
                }


                if (nextTransaction.type != TransactionType.QUICK_DIAL &&
                    appControl.appState.value != AppState.STATE_RUNNING
                ) {
                    delay(1000)
                    continue
                }

                val transaction = transactionQueue.poll() ?: continue

                hasShownStandByMode = false
                withContext(Dispatchers.IO) {
                    try {
                        // Lock the mutex before starting the transaction
                        mutex.lock()
                        showNotification("Processing", "Processing transaction")
                        // Use withTimeoutOrNull in a separate scope to avoid issues with mutex cancellation
                        try {
                            withTimeoutOrNull(TRANSACTION_TIMEOUT_MS) {
                                // Process the transaction without locking the mutex again
                                processTransaction(transaction)
                                lastProcessedTransactionTime = System.currentTimeMillis()
                            } ?: run {
                                // This block executes if the timeout was reached
                                handleTransactionTimeout(transaction)
                            }
                        } finally {
                            // Always unlock the mutex, even if there's a timeout or exception
                            if (mutex.isLocked) {
                                mutex.unlock()
                            }
                        }
                    } catch (e: Exception) {
                        updateTransactionUseCase(
                            transaction.copy(
                                responseMessage = "Failed: ${e.message ?: "Unknown error"}",
                                status = TransactionStatus.FAILED
                            )
                        )

                        // Ensure mutex is unlocked in case of exceptions
                        if (mutex.isLocked) {
                            mutex.unlock()
                        }
                    }
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun processTransaction(transaction: Transaction) {
        val subscriptionId = subscriptionIdFetcher.getUssdSubscriptionId()
        val phoneAccountHandle = subscriptionIdFetcher.getUssdPhoneAccountHandle()
        val maxRetryCount = when (settingsRepository.processingMode.value) {
            ProcessingMode.EXPRESS -> 10
            ProcessingMode.ADVANCED -> 1
            ProcessingMode.HYBRID -> 5
        }

        val maxRetryCountSms = 1

        val maxRetriesReached =
            (transaction.offer?.type == OfferType.SMS && transaction.retries >= maxRetryCountSms) ||
                    (transaction.retries >= maxRetryCount)

        if (maxRetriesReached) {
            updateTransactionUseCase(
                transaction.copy(
                    responseMessage = "Failed after ${transaction.retries} retries: ${transaction.responseMessage}",
                    status = TransactionStatus.FAILED
                )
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

            updateTransactionUseCase(transaction.copy(status = TransactionStatus.PROCESSING))

            when (settingsRepository.processingMode.value) {
                ProcessingMode.ADVANCED -> {
                    when (transaction.type) {
                        TransactionType.SUBSCRIPTION_RENEWAL -> {
                            updatedUssdService(transaction, ussdCode, subscriptionId).await()
                        }

                        TransactionType.AIRTIME_BALANCE_CHECK -> {
                            updatedUssdService(transaction, ussdCode, subscriptionId).await()
                        }

                        else -> {
                            val sessionState =
                                multiStepUssd(ussdCode, phoneAccountHandle).await()

                            when (sessionState) {
                                is UssdSessionState.Success -> {
                                    ussdStepsRepository.clearSteps()
                                    onUssdSuccess(transaction, sessionState.response)
                                }

                                is UssdSessionState.Failure -> {
                                    ussdStepsRepository.clearSteps()
                                    val updatedTransaction = transaction.copy(
                                        responseMessage = sessionState.reason,
                                    )

                                    handleRetry(updatedTransaction, sessionState.reason)
                                }

                                is UssdSessionState.Processing -> {}
                            }
                        }
                    }
                }

                else -> {
                    updatedUssdService(transaction, ussdCode, subscriptionId).await()
                }
            }
        } catch (throwable: Throwable) {
            Log.e(TAG, "USSD Error", throwable)

            updateTransactionUseCase(
                transaction.copy(
                    status = TransactionStatus.FAILED,
                    responseMessage = throwable.message.toString()
                )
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
        val callback = CustomUssdResponseCallback(
            transaction,
            onSuccess = { trans, response ->
                onUssdSuccess(trans, response)
                res.complete(Result.success())
            },
            onFailure = { trans, failureCode, response ->
                if (UssdUtils.isInsufficientAirtimeResponse(response)) {
                    onUssdFailure(trans, response)
                    res.complete(Result.failure())
                    return@CustomUssdResponseCallback
                }

                CoroutineScope(Dispatchers.IO).launch {
                    val retrySuccess = handleRetry(trans, response)
                    res.complete(if (retrySuccess) Result.success() else Result.failure())
                }
            })

        simManager.sendUssdRequest(ussdCode, callback, Handler(Looper.getMainLooper()))
        return res
    }

    private fun onUssdSuccess(transaction: Transaction, response: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateTransactionUseCase(
                    transaction.copy(
                        responseMessage = response,
                        status = TransactionStatus.SUCCESS
                    )
                )

                sendAutoReplyMessageUseCase(transaction, AutoReplyType.SUCCESS)
                incrementAgentCommissionUseCase(transaction.offer)
            } catch (e: Exception) {
                Log.e(TAG, e.message, e)
            }
        }
    }

    private fun onUssdFailure(transaction: Transaction, response: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateTransactionUseCase(
                    transaction.copy(
                        responseMessage = response,
                        status = TransactionStatus.FAILED
                    )
                )

                transactionRepository.resetRetriesForTransactionId(transaction.id)

                rescheduleTransactionIfNeeded(transaction, response)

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

    private suspend fun handleRetry(transaction: Transaction, response: String): Boolean {
        return withContext(Dispatchers.IO) {
            val shouldRetryData = shouldRetryDataOffer(transaction, response)

            when {
                shouldRetryData -> {
                    retryTransaction(transaction)
                    true
                }

                shouldRetrySmsOffer(transaction, response) -> {
                    retryTransaction(transaction)
                    true
                }

                else -> {
                    onUssdFailure(transaction, response)
                    false
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        isRunning = false
        isProcessingQueue = false
        Log.d(TAG, "Service Destroyed")
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        showNotification("Processing", "Processing transaction")
        processQueue()
        return START_STICKY
    }

    private fun shouldRetryDataOffer(trans: Transaction, response: String): Boolean {
        return !isAlreadyRecommendedResponse(response) && !isOkoaJahaziFailureResponse(response) && trans.offer?.type == OfferType.DATA
    }

    private fun shouldRetrySmsOffer(trans: Transaction, response: String): Boolean {
        return isSQLResponseError(response)
    }

    private fun retryTransaction(transaction: Transaction) {
        transaction.retries++
        transactionQueue.put(transaction)
    }


    private fun multiStepUssd(
        ussdCode: String,
        phoneAccountHandle: PhoneAccountHandle,
    ): Deferred<UssdSessionState> {
        val steps = extractSteps(ussdCode)
        if (steps.isEmpty()) {
            throw IllegalArgumentException("Oops! Unable to get the current USSD to process")
        }

        ussdStepsRepository.clearSteps()
        ussdStepsRepository.addSteps(steps.drop(1))

        val firstStep = "*${steps[0]}#"
        val encodedFirstStep = Uri.encode(firstStep)

        ussdSessionManager.resetSession()

        val ussdIntent = Intent(Intent.ACTION_CALL).apply {
            data = "tel:$encodedFirstStep".toUri()
            putExtra("android.telecom.extra.PHONE_ACCOUNT_HANDLE", phoneAccountHandle)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        applicationContext.startActivity(ussdIntent)
        return ussdSessionManager.waitForCompletion()
    }

    private fun extractSteps(ussdCode: String): List<String> {
        val steps = mutableListOf<String>()

        val regex = """^\[\*?([^]]+)](.*)""".toRegex()  // Match first step inside [*...]
        val match = regex.matchEntire(ussdCode)

        if (match != null) {
            val grouped = match.groups[1]?.value ?: ""   // First grouped part (without [ ])
            val remaining = match.groups[2]?.value ?: "" // The rest of the USSD sequence

            steps.add("*$grouped#") // First step retains `*#`

            if (remaining.isNotEmpty()) {
                val remainingSteps = remaining.trimEnd('#').split("*").filter { it.isNotEmpty() }
                steps.addAll(remainingSteps) // Subsequent steps are plain values
            }
        } else {
            // No grouping found, process normally
            val parts = ussdCode.trimEnd('#').split("*").filter { it.isNotEmpty() }
            if (parts.isNotEmpty()) {
                steps.add("*${parts.first()}#") // First step retains `*#`
                steps.addAll(parts.drop(1)) // Remaining steps as plain values
            }
        }

        return steps
    }

    private fun rescheduleTransactionIfNeeded(transaction: Transaction, ussdResponse: String) {
        val excludedTransactionTypes = setOf(
            TransactionType.AIRTIME_BALANCE_CHECK,
            TransactionType.SUBSCRIPTION_RENEWAL
        )

        if (excludedTransactionTypes.contains(transaction.type)) {
            return
        }

        serviceScope.launch {
            if (isAlreadyRecommendedResponse(ussdResponse)) {
                transaction.offer?.let { offer ->
                    if (!offer.autoReschedule) return@launch

                    val rescheduleDateTime =
                        if (offer.settings[OfferSettingKey.RESCHEDULE_TIME] != null) {
                            // Parse the reschedule time and always set it for tomorrow
                            val time = LocalTime.parse(
                                offer.settings[OfferSettingKey.RESCHEDULE_TIME],
                                DateTimeFormatter.ofPattern("HH:mm")
                            )
                            LocalDateTime.of(
                                LocalDate.now().plusDays(1),
                                time
                            )
                        } else {
                            LocalDateTime.now().withHour(0).withMinute(1).withSecond(0).withNano(0)
                                .plusDays(1)
                        }

                    val rescheduleMillis = rescheduleDateTime
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()

                    rescheduleTransactionUseCase(
                        transaction,
                        time = rescheduleMillis,
                        reason = "Rescheduled. Customer has already been recommended this offer today"
                    )
                }
            }

            if (isConnectionProblemResponse(ussdResponse)) {
                val isBalanceCheck = transaction.type == TransactionType.AIRTIME_BALANCE_CHECK
                if (isBalanceCheck) return@launch

                rescheduleTransactionUseCase(
                    transaction,
                    time = getTimeAfterMinutes(3),
                    reason = "Rescheduled. Initial request failed due to connection problems"
                )
            }

            if (isServiceUnavailableResponse(ussdResponse)) {
                rescheduleTransactionUseCase(
                    transaction,
                    time = getTimeAfterMinutes(3),
                    reason = "Rescheduled. Initial request failed due to service unavailable"
                )
            }

            if (isTryAgainLaterResponse(ussdResponse)) {
                rescheduleTransactionUseCase(
                    transaction,
                    time = getTimeAfterMinutes(3),
                )
            }
        }
    }

    private fun handleTransactionTimeout(transaction: Transaction) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateTransactionUseCase(
                    transaction.copy(
                        responseMessage = "Failed: Transaction timed out",
                        status = TransactionStatus.FAILED
                    )
                )
                transactionRepository.resetRetriesForTransactionId(transaction.id)
                if (settingsRepository.processingMode.value == ProcessingMode.ADVANCED) {
                    ussdStepsRepository.clearSteps()
                    ussdSessionManager.resetSession()
                }

            } catch (e: Exception) {
                Log.e(TAG, e.message, e)
            }
        }
    }
}
