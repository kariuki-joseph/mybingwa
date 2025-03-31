package com.example.bingwahybrid.domain.usecase

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.bingwahybrid.domain.enums.ProcessingMode
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.isExpired
import com.example.bingwahybrid.domain.repository.AccessibilityRepository
import com.example.bingwahybrid.domain.repository.DeviceSettingsRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.SubscriptionPlanRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.services.UssdDialerService
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import com.example.bingwahybrid.domain.utils.Responses
import com.example.bingwahybrid.domain.workers.ScheduleTransactionWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

private const val TAG = "DialUssdUseCase"

class DialUssdUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val permissionHandler: PermissionHandlerUseCase,
    private val transactionRepository: TransactionRepository,
    private val subscriptionPlanRepository: SubscriptionPlanRepository,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val settingsRepository: SettingsRepository,
    private val accessibilityRepository: AccessibilityRepository,
    private val deviceSettingsRepository: DeviceSettingsRepository,
    private val appControl: AppControl,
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
                transactionRepository.addLiveTransaction(transaction)

                val isAdvancedMode =
                    settingsRepository.processingMode.value == ProcessingMode.ADVANCED
                val isAccessibilityServiceEnabled =
                    accessibilityRepository.isAccessibilityServiceEnabled.value

                if (isAdvancedMode && !isAccessibilityServiceEnabled) {
                    updateTransactionUseCase(
                        transaction.copy(
                            status = TransactionStatus.FAILED,
                            responseMessage = "Failed. Advanced Mode requires Accessibility service to be enabled. Please enable it in phone's settings then retry"
                        )
                    )
                }

                if (!transactionRepository.ongoingTransactions.add(transaction.id)) {
                    return
                }
                transactionRepository.transactionQueue.add(transaction)

                verifyAutomaticDateAndTimeEnabled()

                if (!isServiceRunning()) {
                    val intent = Intent(context, UssdDialerService::class.java)
                    ContextCompat.startForegroundService(context, intent)
                    Log.d(TAG, "UssdDialerService started.")
                }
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
            Log.e(TAG, e.message, e)
            throw e
        }
    }

    private suspend fun showSubscriptionPlanNotActiveError(transaction: Transaction) {
        updateTransactionUseCase(
            transaction.copy(
                responseMessage = "Failed. You have no active subscription. Please subscribe then retry",
                status = TransactionStatus.FAILED
            )
        )
    }

    private suspend fun checkIfShouldUpdateTokens(transaction: Transaction) {
        val activePlans = subscriptionPlanRepository.getAllPlans()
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

    private fun isServiceRunning(): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        return activityManager.getRunningServices(Integer.MAX_VALUE).any {
            it.service.className == UssdDialerService::class.java.name
        }
    }

    private suspend fun verifyAutomaticDateAndTimeEnabled(){
        if (!deviceSettingsRepository.isAutoTimeEnabled()) {
            transactionRepository.transactionQueue.forEach { queuedTransaction ->
                updateTransactionUseCase(
                    queuedTransaction.copy(
                        status = TransactionStatus.FAILED,
                        responseMessage = Responses.AUTOMATIC_TIME_DISABLED
                    )
                )
            }

            transactionRepository.transactionQueue.clear()
            appControl.pauseApp()
            throw Exception(Responses.AUTOMATIC_TIME_DISABLED)
        }
    }
}