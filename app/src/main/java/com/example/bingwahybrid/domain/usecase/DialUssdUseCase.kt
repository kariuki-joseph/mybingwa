package com.example.bingwahybrid.domain.usecase

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.isExpired
import com.example.bingwahybrid.domain.repository.SubscriptionPlanRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.workers.ScheduleTransactionWorker
import com.example.bingwahybrid.domain.workers.UssdDialerWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

private const val TAG = "DialUssdUseCase"

class DialUssdUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val permissionHandler: PermissionHandlerUseCase,
    private val transactionRepository: TransactionRepository,
    private val subscriptionPlanRepository: SubscriptionPlanRepository,
    private val updateTransactionStatusUseCase: UpdateTransactionStatusUseCase,
    private val updateTransactionResponseUseCase: UpdateTransactionResponseUseCase,
) {
    suspend operator fun invoke(
        transaction: Transaction,
        time: Long = System.currentTimeMillis(),
    ) {
        if (!permissionHandler.hasNecessaryPermissions()) {
            permissionHandler.requestNecessaryPermissions(context as Activity)
            return
        }

        if (!subscriptionPlanRepository.hasActivePlan() && transaction.type != TransactionType.SUBSCRIPTION_RENEWAL) {
            showSubscriptionPlanNotActiveError(transaction)
            return
        }

        checkIfShouldUpdateTokens(transaction)

        try {
            val delay = maxOf(0, time - System.currentTimeMillis())
            val oneMinuteInMillis = TimeUnit.MINUTES.toMillis(1)

            if (delay in 0..oneMinuteInMillis) {
                transactionRepository.transactionQueue.add(transaction)
                Log.d(
                    TAG,
                    "Transaction added to queue instead of scheduling. Queue size: ${transactionRepository.transactionQueue.size}"
                )

                val ussdWork = OneTimeWorkRequestBuilder<UssdDialerWorker>().build()
                WorkManager.getInstance(context)
                    .enqueueUniqueWork("UssdDialWork", ExistingWorkPolicy.KEEP, ussdWork)
            } else {
                val inputData = Data.Builder()
                    .putString(ScheduleTransactionWorker.TRANSACTION_ID, transaction.id.toString())
                    .build()

                val workRequest = OneTimeWorkRequestBuilder<ScheduleTransactionWorker>()
                    .setInputData(inputData)
                    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                    .addTag(transaction.id.toString())
                    .build()

                WorkManager.getInstance(context)
                    .enqueueUniqueWork(
                        transaction.id.toString(),
                        ExistingWorkPolicy.REPLACE,
                        workRequest
                    )
            }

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