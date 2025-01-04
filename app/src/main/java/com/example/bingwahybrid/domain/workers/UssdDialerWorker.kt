package com.example.bingwahybrid.domain.workers

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.telephony.TelephonyManager
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bingwahybrid.data.di.WorkerEntryPoint
import com.example.bingwahybrid.data.enums.OfferType
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.usecase.GetTransactionUseCase
import com.example.bingwahybrid.domain.usecase.IncrementAgentCommissionUseCase
import com.example.bingwahybrid.domain.usecase.IncrementCustomerBalanceUseCase
import com.example.bingwahybrid.domain.usecase.SendAutoReplyMessageUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionResponseUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionStatusUseCase
import com.example.bingwahybrid.domain.utils.Constants
import com.example.bingwahybrid.domain.utils.CustomUssdResponseCallback
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.future.await
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID
import java.util.concurrent.CompletableFuture

private const val TAG = "UssdWorker"

class UssdDialerWorker(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {

    private var transactionRepository: TransactionRepository
    private var prefsRepository: PrefsRepository
    private var incrementCustomerBalanceUseCase: IncrementCustomerBalanceUseCase
    private var getTransactionUseCase: GetTransactionUseCase
    private val updateTransactionStatusUseCase: UpdateTransactionStatusUseCase
    private val updateTransactionResponseUseCase: UpdateTransactionResponseUseCase
    private val incrementAgentCommissionUseCase: IncrementAgentCommissionUseCase
    private val sendAutoReplyMessageUseCase: SendAutoReplyMessageUseCase

    init {
        val entryPoint = EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        transactionRepository = entryPoint.transactionRepository()
        prefsRepository = entryPoint.prefsRepository()
        incrementCustomerBalanceUseCase = entryPoint.incrementCustomerBalanceUseCase()
        getTransactionUseCase = entryPoint.getTransactionUseCase()
        updateTransactionStatusUseCase = entryPoint.getUpdateTransactionStatusUseCase()
        updateTransactionResponseUseCase = entryPoint.getUpdateTransactionReposeUseCase()
        incrementAgentCommissionUseCase = entryPoint.incrementAgentCommissionUseCase()
        sendAutoReplyMessageUseCase = entryPoint.sendAutoReplyMessageUseCase()
    }

    override suspend fun doWork(): Result {
        if (prefsRepository.getSetting(AppSetting.IS_USSD_PROCESSING).toBoolean()) {
            return Result.retry()
        }

        val transactionId = UUID.fromString(inputData.getString(Constants.KEY_TRANSACTION_ID) ?: "")
            ?: return Result.failure()
        val ussd = inputData.getString(Constants.KEY_USSD) ?: ""
        val subscriptionId = inputData.getInt(Constants.KEY_SUBSCRIPTION_ID, 0)
        val retryCount =
            prefsRepository.getUssdRetriesForTransaction(transactionId)
        val transaction = transactionRepository.getTransactionById(transactionId)
        val offer = transaction.offer

        Log.d(
            TAG,
            "Dialing USSD using parameters: ussd: $ussd, subscriptionId: $subscriptionId, transactionId: $transactionId"
        )


        if (retryCount >= prefsRepository.getMaxUssdRetries() && offer?.type == OfferType.SMS) {
            Log.e(TAG, "Max reties reached for transactionId: $transactionId")
            CoroutineScope(Dispatchers.IO).launch {
                updateTransactionStatusUseCase(transactionId, TransactionStatus.FAILED)
                transaction.offer.price.let {
                    incrementCustomerBalanceUseCase(transaction.customer, it)
                }
            }

            return Result.failure()
        }

        return withContext(Dispatchers.IO) {
            return@withContext try {
                CoroutineScope(Dispatchers.IO).launch {
                    prefsRepository.incrementUssdRetriesForTransaction(transactionId)
                }

                val result = updatedUssdService(ussd, subscriptionId, transactionId.toString()).await()
                result
            } catch (throwable: Throwable) {
                Log.e(
                    TAG, "Failed to run USSD for transaction $transactionId, retrying...", throwable
                )
                CoroutineScope(Dispatchers.IO).launch {
                    updateTransactionStatusUseCase(transactionId, TransactionStatus.FAILED)
                }
                return@withContext Result.retry()
            }
        }
    }


    @SuppressLint("MissingPermission", "NewApi")
    private fun updatedUssdService(
        ussdCode: String,
        subscriptionId: Int,
        transactionId: String,
    ): CompletableFuture<Result> {
        val res = CompletableFuture<Result>()

        val tm = applicationContext.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        val simManager: TelephonyManager = tm.createForSubscriptionId(subscriptionId)

        val callback = CustomUssdResponseCallback(transactionId, onSuccess = { id, response ->
            Log.d(TAG, "USSD Success with response : $response")

            CoroutineScope(Dispatchers.IO).launch {
                val transaction = getTransactionUseCase(UUID.fromString(id))
                updateTransactionResponseUseCase(UUID.fromString(id), response)
                updateTransactionStatusUseCase(UUID.fromString(id), TransactionStatus.SUCCESS)
                sendAutoReplyMessageUseCase(transaction, AutoReplyType.SUCCESS)

                transaction.offer?.let { offer ->
                    if (offer.type != OfferType.DATA) return@launch

                    val now = System.currentTimeMillis()
                    val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val currentDate = dateFormatter.format(now)
                    incrementAgentCommissionUseCase(currentDate, offer.price)
                }
                res.complete(Result.success())
            }
        }, onFailure = { id, failureCode, response ->
            Log.d(TAG, "USSD Failed with code: $failureCode  Response: $response")

            CoroutineScope(Dispatchers.IO).launch {
                val transaction = getTransactionUseCase(UUID.fromString(id))

                updateTransactionResponseUseCase(UUID.fromString(id), response)
                updateTransactionStatusUseCase(UUID.fromString(id), TransactionStatus.FAILED)

                if (checkAlreadyRecommended(response)) {
                    sendAutoReplyMessageUseCase(transaction, AutoReplyType.ALREADY_RECOMMENDED)
                } else {
                    sendAutoReplyMessageUseCase(transaction, AutoReplyType.FAILED)
                }

                transaction.offer?.price?.let {
                    incrementCustomerBalanceUseCase(transaction.customer, it)
                }
                res.complete(Result.failure())
            }
        })
        simManager.sendUssdRequest(ussdCode, callback, Handler(Looper.getMainLooper()))
        return res
    }

    private fun checkAlreadyRecommended(response: String): Boolean {
        return response.contains("already recommended", ignoreCase = true)
    }
}