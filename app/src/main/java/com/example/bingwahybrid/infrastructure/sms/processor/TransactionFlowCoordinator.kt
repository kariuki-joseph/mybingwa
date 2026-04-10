package com.example.bingwahybrid.infrastructure.sms.processor

import android.content.Context
import android.util.Log
import androidx.work.WorkManager
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotSessionRepository
import com.example.bingwahybrid.domain.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.sms.enums.SmsType
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.exception.InvalidMessageFormatException
import com.example.bingwahybrid.domain.exception.RecommendationExpiredException
import com.example.bingwahybrid.domain.exception.RecommendationTimedOutException
import com.example.bingwahybrid.domain.messaging.usecase.SendAutoReplyMessageUseCase
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.repository.BalanceRepository
import com.example.bingwahybrid.domain.app_lifecycle.interfaces.AppControl
import com.example.bingwahybrid.domain.customers.exceptions.UnmaskNumberException
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.sms.model.BingwaSokoniCommissionMessage
import com.example.bingwahybrid.domain.sms.usecases.CreateSmsTransactionUseCase
import com.example.bingwahybrid.domain.sms.usecases.ExtractMessageDetailsUseCase
import com.example.bingwahybrid.domain.sms.usecases.ValidateMessageUseCase
import com.example.bingwahybrid.domain.sms.utils.getSmsType
import com.example.bingwahybrid.domain.transactions.usecase.GetLastBingwaTransactionForCustomerUseCase
import com.example.bingwahybrid.domain.customers.enums.CustomerSource
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.usecase.RetryTransactionUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

private const val TAG = "SmsProcessor"

class TransactionFlowCoordinator @Inject constructor(
    @ApplicationContext private val context: Context,
    private val validateMessageUseCase: ValidateMessageUseCase,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val extractMessageDetailsUseCase: ExtractMessageDetailsUseCase,
    private val offerRepository: OfferRepository,
    private val createSmsTransactionUseCase: CreateSmsTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
    private val sendAutoReplyMessageUseCase: SendAutoReplyMessageUseCase,
    private val getLastBingwaTransactionForCustomerUseCase: GetLastBingwaTransactionForCustomerUseCase,
    private val appControl: AppControl,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val balanceRepository: BalanceRepository,
    private val retryTransactionUseCase: RetryTransactionUseCase,
    private val engageBotSessionRepository: EngageBotSessionRepository,
    private val customerRepository: CustomerRepository
) {

    fun process(message: String, sender: String, simSlot: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                validateMessageUseCase(message, sender, simSlot)
                val smsType = getSmsType(message)

                if (smsType == SmsType.AIRTIME_BALANCE) {
                    balanceRepository.parseAndUpdateAirtimeBalance(message)
                    return@launch
                }

                if (smsType == SmsType.BINGWA_SOKONI_COMMISSION) {
                    processBingwaSokoniCommissionMessage(message)
                    return@launch
                }

                val sms = extractMessageDetailsUseCase(message)
                if (sms.senderPhone.isEmpty()) {
                    throw Exception("Cannot process message: sender phone is empty")
                }

                val customer = getOrCreateCustomerUseCase(
                    phone = sms.senderPhone,
                    name = sms.senderName,
                    source = CustomerSource.MpesaTransaction,
                )
                val offer = offerRepository.getOfferByPrice(sms.amount)
                val transaction = createSmsTransactionUseCase(customer, offer, sms)

                if (appControl.appState.value == AppState.STATE_PAUSED) {
                    if (offer != null) {
                        updateTransactionUseCase(
                            transaction.copy(
                                responseMessage = "App processing has been paused",
                                status = TransactionStatus.PAUSED
                            )
                        )

                        sendAutoReplyMessageUseCase(transaction, AutoReplyType.APP_PAUSED)
                    }

                    if (offer == null) {
                        sendAutoReplyMessageUseCase(transaction, AutoReplyType.OFFER_UNAVAILABLE)
                    }
                }

                if (appControl.appState.value == AppState.STATE_RUNNING) {
                    if (offer == null) {
                        sendAutoReplyMessageUseCase(transaction, AutoReplyType.OFFER_UNAVAILABLE)
                    }

                    offer?.let {
                        dialUssdUseCase(transaction)
                    }
                }
            } catch (e: UnmaskNumberException) {
                processFailedToUnmaskTransaction(message)
            } catch (e: RecommendationTimedOutException) {
                processRecommendationTimeoutMessage(e.phoneNumber)
            } catch (e: RecommendationExpiredException) {
                processRecommendationExpiredMessage(e.phoneNumber)
            } catch (e: InvalidMessageFormatException) {
                println("Invalid message format: ${e.message}")
            } catch (e: Exception) {
                Log.e(TAG, e.message, e)
            }
        }
    }

    private fun processRecommendationTimeoutMessage(phoneNumber: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val customer = getOrCreateCustomerUseCase(phoneNumber, phoneNumber)
                val transaction =
                    getLastBingwaTransactionForCustomerUseCase(customer) ?: return@launch

                if (transaction.status in setOf(
                        TransactionStatus.FAILED,
                        TransactionStatus.FAILED_ALREADY_RECOMMENDED,
                        TransactionStatus.RESCHEDULED
                    )
                ) {
                    transaction.offer?.let {
                        retryTransactionUseCase(transaction)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, e.message.toString())
            }
        }
    }

    private fun processRecommendationExpiredMessage(phoneNumber: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val customer = getOrCreateCustomerUseCase(phoneNumber, phoneNumber)
                val transaction =
                    getLastBingwaTransactionForCustomerUseCase(customer) ?: return@launch
                if (transaction.deletedAt != null) {
                    return@launch
                }

                updateTransactionUseCase(transaction.copy(responseMessage = "Retrying after recommendation expired"))

                transaction.offer?.let {
                    retryTransactionUseCase(transaction)
                }

            } catch (e: Exception) {
                Log.e(TAG, e.message.toString())
            }
        }
    }

    private fun processBingwaSokoniCommissionMessage(message: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val commissionMessage = BingwaSokoniCommissionMessage(message = message)
                val customerPhone = commissionMessage.customerNumber

                if (customerPhone.isEmpty()) return@launch

                val customer = getOrCreateCustomerUseCase(customerPhone, customerPhone)

                val lastTransaction =
                    getLastBingwaTransactionForCustomerUseCase(customer) ?: return@launch

                if (lastTransaction.status != TransactionStatus.SUCCESS) {
                    updateTransactionUseCase(
                        lastTransaction.copy(
                            status = TransactionStatus.SUCCESS,
                            responseMessage = "Transaction completed successfully via Bingwa Sokoni Commission",
                        )
                    )

                    cleanupTransactionWorkers(lastTransaction)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to process commission message", e)
            }
        }
    }

    private suspend fun cleanupTransactionWorkers(transaction: Transaction) {
        when (transaction.status) {
            TransactionStatus.RESCHEDULED -> {
                WorkManager.getInstance(context).cancelAllWorkByTag(transaction.id.toString())
            }

            TransactionStatus.ENGAGE_BOT_ACTIVE -> {
                transaction.customer.stableId?.let { engageBotSessionRepository.endSession(it) }
            }

            else -> {}
        }
    }

    private fun processFailedToUnmaskTransaction(message: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val sms = extractMessageDetailsUseCase(message)
                val maskedCustomerPhone = "0700***000"

                val customer = Customer(
                    id = maskedCustomerPhone.hashCode(),
                    stableId = UUID.randomUUID(),
                    phone = maskedCustomerPhone,
                    name = "Unknown Customer"
                )

                if (!customerRepository.isCustomerRegistered(maskedCustomerPhone)) {
                    customerRepository.insertCustomer(customer)
                }

                val offer = offerRepository.getOfferByPrice(sms.amount)
                val transaction = createSmsTransactionUseCase(customer, offer, sms)

                updateTransactionUseCase(
                    transaction.copy(
                        responseMessage = "Failed to unmask customer number for this transaction",
                        status = TransactionStatus.FAILED
                    )
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error processing failed to unmask transaction", e)
            }
        }
    }
}