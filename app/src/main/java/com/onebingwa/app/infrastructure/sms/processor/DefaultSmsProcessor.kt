package com.onebingwa.app.infrastructure.sms.processor

import android.util.Log
import com.onebingwa.app.domain.app_lifecycle.interfaces.AppControl
import com.onebingwa.app.domain.customers.enums.CustomerSource
import com.onebingwa.app.domain.customers.exceptions.UnmaskNumberException
import com.onebingwa.app.domain.customers.repository.CustomerRepository
import com.onebingwa.app.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.onebingwa.app.domain.transactions.engine.DialUssdUseCase
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.enums.AutoReplyType
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.exception.InvalidMessageFormatException
import com.onebingwa.app.domain.exception.RecommendationExpiredException
import com.onebingwa.app.domain.exception.RecommendationTimedOutException
import com.onebingwa.app.domain.messaging.usecase.SendAutoReplyMessageUseCase
import com.onebingwa.app.domain.messaging.usecase.SendSmsUseCase
import com.onebingwa.app.offers.domain.usecase.ResolveOfferForReceivedAmountUseCase
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
import com.onebingwa.app.domain.sms.usecases.CreateSmsTransactionUseCase
import com.onebingwa.app.domain.sms.usecases.ExtractMessageDetailsUseCase
import com.onebingwa.app.domain.sms.usecases.ValidateMessageUseCase
import com.onebingwa.app.domain.transactions.usecases.RetryTransactionUseCase
import com.onebingwa.app.domain.transactions.usecases.UpdateTransactionUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "DefaultTransactionProcessor"

class DefaultSmsProcessor @Inject constructor(
    private val validateMessageUseCase: ValidateMessageUseCase,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val extractMessageDetailsUseCase: ExtractMessageDetailsUseCase,
    private val resolveOfferForReceivedAmount: ResolveOfferForReceivedAmountUseCase,
    private val createSmsTransactionUseCase: CreateSmsTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
    private val sendAutoReplyMessageUseCase: SendAutoReplyMessageUseCase,
    private val transactionRepository: TransactionRepository,
    private val appControl: AppControl,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val retryTransactionUseCase: RetryTransactionUseCase,
    private val customerRepository: CustomerRepository,
    private val sendSmsUseCase: SendSmsUseCase,
) {

    fun process(
        message: String,
        sender: String,
        simSlot: Int,
        subscriptionId: Int? = null,
        namespace: String? = null,
    ) {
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

                val offer = resolveOfferForReceivedAmount(sms.amount, namespace)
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
                processFailedToUnmaskTransaction(message, simSlot, subscriptionId, namespace)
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

    private fun processFailedToUnmaskTransaction(
        message: String,
        simSlot: Int,
        subscriptionId: Int?,
        namespace: String?,
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val sms = extractMessageDetailsUseCase(message)

                val maskedCustomer = customerRepository.getDefaultMaskedCustomer()

                if (!customerRepository.isCustomerRegistered(maskedCustomer.phone)) {
                    customerRepository.insertCustomer(maskedCustomer)
                }

                val offer = resolveOfferForReceivedAmount(sms.amount, namespace)
                val transaction = createSmsTransactionUseCase(maskedCustomer, offer, sms)

                sendSmsUseCase("334", message, simSlot = simSlot, subscriptionId = subscriptionId)

                updateTransactionUseCase(
                    transaction.copy(
                        responseMessage = "Failed to unmask customer number for this transaction. Transaction will be processed once the customer accepts the unmasking request",
                        status = TransactionStatus.FAILED
                    )
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error processing failed to unmask transaction", e)
            }
        }
    }
}