package com.example.bingwahybrid.domain.usecase

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import androidx.work.workDataOf
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.isExpired
import com.example.bingwahybrid.domain.repository.SubscriptionPlanRepository
import com.example.bingwahybrid.domain.utils.Constants
import com.example.bingwahybrid.domain.workers.UssdDialerWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Inject

private const val TAG = "DialUssdUseCase"

class DialUssdUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val permissionHandler: PermissionHandlerUseCase,
    private val subscriptionIdFetcher: SubscriptionIdFetcherUseCase,
    private val subscriptionPlanRepository: SubscriptionPlanRepository,
    private val getTransactionUseCase: GetTransactionUseCase,
    private val updateTransactionStatusUseCase: UpdateTransactionStatusUseCase,
    private val updateTransactionResponseUseCase: UpdateTransactionResponseUseCase,
    private val incrementCustomerBalanceUseCase: IncrementCustomerBalanceUseCase,
) {
    suspend operator fun invoke(
        ussdCode: String,
        transactionId: String,
        time: Long = System.currentTimeMillis(),
    ) {
        if (!permissionHandler.hasNecessaryPermissions()) {
            permissionHandler.requestNecessaryPermissions(context as Activity)
            return
        }

        try {
            val transaction = getTransactionUseCase(UUID.fromString(transactionId))

            if (!subscriptionPlanRepository.hasActivePlan() && transaction.type != TransactionType.SUBSCRIPTION_RENEWAL) {
                showSubscriptionPlanNotActiveError(transaction)
                return
            }

            checkIfShouldUpdateTokens(transaction)

            val subscriptionId = subscriptionIdFetcher.getUssdSubscriptionId()

            val workData = workDataOf(
                Constants.KEY_TRANSACTION_ID to transactionId,
                Constants.KEY_USSD to ussdCode,
                Constants.KEY_SUBSCRIPTION_ID to subscriptionId
            )

            val delay = time - System.currentTimeMillis()
            val ussdWork = OneTimeWorkRequestBuilder<UssdDialerWorker>().setInitialDelay(
                delay,
                TimeUnit.MILLISECONDS
            ).setBackoffCriteria(
                BackoffPolicy.LINEAR,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS
            )
                .setInputData(workData)
                .addTag(transactionId).build()

            WorkManager.getInstance(context)
                .enqueueUniqueWork(transactionId, ExistingWorkPolicy.REPLACE, ussdWork)
        } catch (e: Exception) {
            Log.d(TAG, e.message, e)
        }
    }

    private suspend fun showSubscriptionPlanNotActiveError(transaction: Transaction) {
        updateTransactionResponseUseCase(
            transaction.id,
            "Failed. You have no active subscription. Please subscribe then retry"
        )
        updateTransactionStatusUseCase(transaction.id, TransactionStatus.FAILED)
        transaction.offer?.let { incrementCustomerBalanceUseCase(transaction.customer, it.price) }
    }

    private suspend fun checkIfShouldUpdateTokens(transaction: Transaction) {
        val activePlans = subscriptionPlanRepository.getActivePlans()
        val isSubscriptionRenewal = transaction.type == TransactionType.SUBSCRIPTION_RENEWAL

        val hasActiveUnlimitedPlan = activePlans.any { plan ->
            plan.type == SubscriptionType.UNLIMITED && !plan.isExpired()
        }

        if (!hasActiveUnlimitedPlan && !isSubscriptionRenewal) {
            val hasValidLimitedPlan = activePlans.any { plan ->
                plan.type == SubscriptionType.LIMITED && !plan.isExpired()
            }

            if (hasValidLimitedPlan) {
                subscriptionPlanRepository.decrementTokens(1)
                Log.d(
                    TAG,
                    "Decremented one token from a limited plan because there is no active unlimited plan."
                )
            } else {
                Log.d(TAG, "No valid LIMITED plans available to decrement tokens from.")
            }
        } else {
            Log.d(
                TAG,
                "Conditions not met for decrementing tokens: hasActiveUnlimitedPlan=$hasActiveUnlimitedPlan, isSubscriptionRenewal=$isSubscriptionRenewal"
            )
        }
    }

}