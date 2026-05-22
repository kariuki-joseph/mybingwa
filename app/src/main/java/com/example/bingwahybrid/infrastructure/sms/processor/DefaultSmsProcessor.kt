package com.example.bingwahybrid.infrastructure.sms.processor

import android.util.Log
import com.example.bingwahybrid.domain.app_lifecycle.interfaces.AppControl
import com.example.bingwahybrid.domain.customers.enums.CustomerSource
import com.example.bingwahybrid.domain.customers.exceptions.UnmaskNumberException
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.exception.InvalidMessageFormatException
import com.example.bingwahybrid.domain.exception.RecommendationExpiredException
import com.example.bingwahybrid.domain.exception.RecommendationTimedOutException
import com.example.bingwahybrid.domain.messaging.usecase.SendAutoReplyMessageUseCase
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.sms.usecases.CreateSmsTransactionUseCase
import com.example.bingwahybrid.domain.sms.usecases.ExtractMessageDetailsUseCase
import com.example.bingwahybrid.domain.sms.usecases.ValidateMessageUseCase
import com.example.bingwahybrid.domain.usecase.RetryTransactionUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

private const val TAG = "DefaultTransactionProcessor"

class DefaultSmsProcessor @Inject constructor(
    private val validateMessageUseCase: ValidateMessageUseCase,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val extractMessageDetailsUseCase: ExtractMessageDetailsUseCase,
    private val offerRepository: OfferRepository,
    private val createSmsTransactionUseCase: CreateSmsTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
    private val sendAutoReplyMessageUseCase: SendAutoReplyMessageUseCase,
    private val transactionRepository: TransactionRepository,
    private val appControl: AppControl,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val retryTransactionUseCase: RetryTransactionUseCase,
    private val customerRepository: CustomerRepository
) {

    fun process(message: String, sender: String, simSlot: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                validateMessageUseCase(message, sender, simSlot)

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
                    transactionRepository.getFirstBingwaTransactionTodayForCustomer(customer)
                        ?: return@launch

                if (transaction.status in setOf(
                        TransactionStatus.FAILED,
                        TransactionStatus.FAILED_ALREADY_RECOMMENDED,
                        TransactionStatus.RESCHEDULED,
                        TransactionStatus.ENGAGE_BOT_ACTIVE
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
                    transactionRepository.getFirstBingwaTransactionTodayForCustomer(customer)
                        ?: return@launch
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