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
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.enums.OfferType
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.usecase.DecrementCustomerBalanceUseCase
import com.example.bingwahybrid.domain.usecase.GetTransactionUseCase
import com.example.bingwahybrid.domain.usecase.IncrementAgentCommissionUseCase
import com.example.bingwahybrid.domain.usecase.IncrementCustomerBalanceUseCase
import com.example.bingwahybrid.domain.usecase.SendAutoReplyMessageUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionResponseUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionStatusUseCase
import com.example.bingwahybrid.domain.utils.Constants
import com.example.bingwahybrid.domain.utils.CustomUssdResponseCallback
import com.example.bingwahybrid.domain.utils.isAlreadyRecommendedResponse
import com.example.bingwahybrid.domain.utils.isOutOfServiceResponse
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.future.await
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import java.util.concurrent.CompletableFuture

private const val TAG = "UssdDialerWorker"

class UssdDialerWorker(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {

    private var transactionRepository: TransactionRepository
    private var prefsRepository: PrefsRepository
    private var incrementCustomerBalanceUseCase: IncrementCustomerBalanceUseCase
    private var decrementCustomerBalanceUseCase: DecrementCustomerBalanceUseCase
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
        decrementCustomerBalanceUseCase = entryPoint.decrementCustomerBalanceUseCase()
        getTransactionUseCase = entryPoint.getTransactionUseCase()
        updateTransactionStatusUseCase = entryPoint.getUpdateTransactionStatusUseCase()
        updateTransactionResponseUseCase = entryPoint.getUpdateTransactionReposeUseCase()
        incrementAgentCommissionUseCase = entryPoint.incrementAgentCommissionUseCase()
        sendAutoReplyMessageUseCase = entryPoint.sendAutoReplyMessageUseCase()
    }

    override suspend fun doWork(): Result {
        if (prefsRepository.getSetting(AppSetting.IS_USSD_PROCESSING).toBoolean()) {
            Log.d(TAG, "Existing USSD session exists. Retrying...")
            return Result.retry()
        }

        val transactionId = UUID.fromString(inputData.getString(Constants.KEY_TRANSACTION_ID) ?: "")
            ?: return Result.failure()
        val ussd = inputData.getString(Constants.KEY_USSD) ?: ""
        val subscriptionId = inputData.getInt(Constants.KEY_SUBSCRIPTION_ID, 0)
        val maxRetryCount = 7
        val maxRetryCountSms = 2
        val transaction = transactionRepository.getTransactionById(transactionId)
            ?: return Result.failure()
        val offer = transaction.offer

        if (transaction.retries >= maxRetryCountSms && transaction.offer?.type == OfferType.SMS) {
            updateTransactionResponseUseCase(transaction.id, "Failed: Max retries of ${transaction.retries} reached")
            updateTransactionStatusUseCase(transaction.id, TransactionStatus.FAILED)
            transactionRepository.resetRetriesForTransaction(transaction.id)
            return Result.failure()
        }

        if (transaction.retries >= maxRetryCount) {
            updateTransactionResponseUseCase(transaction.id, "Failed: Max retries of ${transaction.retries} reached")
            updateTransactionStatusUseCase(transaction.id, TransactionStatus.FAILED)
            transactionRepository.resetRetriesForTransaction(transaction.id)
            return Result.failure()
        }

        transactionRepository.incrementRetriesForTransaction(transaction.id)
        prefsRepository.saveSetting(AppSetting.IS_USSD_PROCESSING, true.toString())

        Log.d(
            TAG,
            "Dialing USSD using params: " +
                    "ussd: $ussd, " +
                    "subscriptionId: $subscriptionId, " +
                    "offer: $offer"
        )

        return withContext(Dispatchers.IO) {
            return@withContext try {
                updatedUssdService(transaction, ussd, subscriptionId).await()
            } catch (throwable: Throwable) {
                Log.e(TAG, "USSD Error", throwable)
                updateTransactionStatusUseCase(transactionId, TransactionStatus.FAILED)
                prefsRepository.saveSetting(AppSetting.IS_USSD_PROCESSING, false.toString())
                return@withContext Result.retry()
            }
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
                CoroutineScope(Dispatchers.IO).launch {
                    prefsRepository.saveSetting(AppSetting.IS_USSD_PROCESSING, false.toString())
                }
                onUssdSuccess(trans, response)
                res.complete(Result.success())
            },
            onFailure = { trans, failureCode, response ->
                CoroutineScope(Dispatchers.IO).launch {
                    prefsRepository.saveSetting(AppSetting.IS_USSD_PROCESSING, false.toString())

                    val isOutOfServiceRetryEnabled =
                        prefsRepository.getSetting(AppSetting.AUTO_RETRY_SERVICE_UNAVAILABLE_RESPONSE)
                            .toBoolean()
                    if (isOutOfServiceResponse(response) && isOutOfServiceRetryEnabled) {
                        res.complete(Result.retry())
                        return@launch
                    }
                }

                if (!isAlreadyRecommendedResponse(response) && trans.offer?.type == OfferType.DATA) {
                    Log.d(TAG, "Data Offer failed, retrying...")
                    res.complete(Result.retry())
                } else {
                    Log.d(TAG, "Offer failed. Invoking USSD failure")
                    onUssdFailure(trans, failureCode, response)
                    res.complete(Result.failure())
                }
            })

        simManager.sendUssdRequest(ussdCode, callback, Handler(Looper.getMainLooper()))
        return res
    }

    private fun onUssdSuccess(transaction: Transaction, response: String) {
        Log.d(TAG, "USSD Success with response : $response")
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // decrement balance if original transaction was failed
                if (transaction.status == TransactionStatus.FAILED) {
                    transaction.offer?.price?.let {
                        decrementCustomerBalanceUseCase(transaction.customer, it)
                    }
                }

                updateTransactionResponseUseCase(transaction.id, response)
                updateTransactionStatusUseCase(transaction.id, TransactionStatus.SUCCESS)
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
                updateTransactionResponseUseCase(transaction.id, response)
                updateTransactionStatusUseCase(transaction.id, TransactionStatus.FAILED)
                if (isAlreadyRecommendedResponse(response)) {
                    sendAutoReplyMessageUseCase(transaction, AutoReplyType.ALREADY_RECOMMENDED)
                } else {
                    sendAutoReplyMessageUseCase(transaction, AutoReplyType.FAILED)
                }
                transaction.offer?.price?.let {
                    incrementCustomerBalanceUseCase(transaction.customer, it)
                }
            } catch (e: Exception) {
                Log.e(TAG, e.message, e)
            }

        }
    }
}