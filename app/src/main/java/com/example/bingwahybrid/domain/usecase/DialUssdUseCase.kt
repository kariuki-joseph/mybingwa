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
import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.enums.ProcessingMode
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.exception.OfferNotActiveException
import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.isExpired
import com.example.bingwahybrid.domain.repository.AccessibilityRepository
import com.example.bingwahybrid.domain.repository.DeviceSettingsRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.SubscriptionPlanRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.services.UssdDialerService
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import com.example.bingwahybrid.domain.usecase.customer.exceptions.CustomerBlackListedException
import com.example.bingwahybrid.domain.utils.Responses
import com.example.bingwahybrid.domain.workers.ScheduleTransactionWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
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
    private val sendAutoReplyMessageUseCase: SendAutoReplyMessageUseCase,
) {
    suspend operator fun invoke(
        transaction: Transaction,
        time: Long = System.currentTimeMillis(),
    ) {
        try {
            if (transaction.status == TransactionStatus.SUCCESS) {
                return
            }

            if (!permissionHandler.hasNecessaryPermissions()) {
                permissionHandler.requestNecessaryPermissions(context as Activity)
                return
            }

            val excludedTypes = setOf(
                TransactionType.SUBSCRIPTION_RENEWAL,
                TransactionType.AIRTIME_BALANCE_CHECK
            )

            if (!subscriptionPlanRepository.hasActivePlan() && transaction.type !in excludedTypes) {
                showSubscriptionPlanNotActiveError(transaction)
                return
            }

            checkIfShouldUpdateTokens(transaction)


            val delay = maxOf(0, time - System.currentTimeMillis())
            val oneMinuteInMillis = TimeUnit.MINUTES.toMillis(1)

            if (delay in 0..oneMinuteInMillis) {
                transactionRepository.addLiveTransaction(transaction)
                validateCustomerNotBlackListed(transaction.customer, transaction)
                validateOfferIsActive(transaction.offer, transaction)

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

        } catch (e: CustomerBlackListedException) {
            processBlackListedCustomer(e.customer, transaction)
        } catch (e: OfferNotActiveException) {
            updateTransactionUseCase(
                transaction.copy(
                    status = TransactionStatus.FAILED_OFFER_DEACTIVATED,
                    responseMessage = e.message ?: "Offer is not active"
                )
            )
        } catch (e: Exception) {
            updateTransactionUseCase(
                transaction.copy(
                    status = TransactionStatus.FAILED,
                    responseMessage = e.message
                        ?: "An error occurred while processing the transaction"
                )
            )
        } catch (e: Exception) {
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

        val excludedTypes = setOf(
            TransactionType.SUBSCRIPTION_RENEWAL,
            TransactionType.AIRTIME_BALANCE_CHECK
        )

        if (excludedTypes.contains(transaction.type)) return

        val hasUnlimited =
            activePlans.any { it.type == SubscriptionType.UNLIMITED && !it.isExpired() }
        val hasLimited = activePlans.any { it.type == SubscriptionType.LIMITED && !it.isExpired() }

        if (!hasUnlimited && hasLimited) {
            subscriptionPlanRepository.decrementTokens(1)
        }
    }

    private fun isServiceRunning(): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        return activityManager.getRunningServices(Integer.MAX_VALUE).any {
            it.service.className == UssdDialerService::class.java.name
        }
    }

    private suspend fun verifyAutomaticDateAndTimeEnabled() {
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

    private fun validateCustomerNotBlackListed(customer: Customer, transaction: Transaction) {
        val shouldNotBlackListTypes = setOf(
            TransactionType.AIRTIME_BALANCE_CHECK,
            TransactionType.SUBSCRIPTION_RENEWAL,
        )

        if (shouldNotBlackListTypes.contains(transaction.type)) {
            return
        }

        if (customer.isBlackListed) {
            throw CustomerBlackListedException(customer)
        }
    }

    private fun processBlackListedCustomer(customer: Customer, transaction: Transaction) {
        CoroutineScope(Dispatchers.IO).launch {
            val firstName = customer.name.split(" ").firstOrNull() ?: customer.name
            updateTransactionUseCase(
                transaction.copy(
                    status = TransactionStatus.BLOCKED,
                    responseMessage = "Failed. You have blacklisted $firstName from receiving offers"
                )
            )

            sendAutoReplyMessageUseCase(transaction, AutoReplyType.CUSTOMER_BLOCKED)
        }
    }

    private fun validateOfferIsActive(offer: Offer?, transaction: Transaction) {
        val excludeTransactions = setOf(
            TransactionType.AIRTIME_BALANCE_CHECK,
            TransactionType.SUBSCRIPTION_RENEWAL,
        )

        if (excludeTransactions.contains(transaction.type)) {
            return
        }

        if (offer != null && !offer.isActive) {
            throw OfferNotActiveException("Offer is not currently active. Please activate this offer before dialing.")
        }
    }
}

