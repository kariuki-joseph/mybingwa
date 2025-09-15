package com.example.bingwahybrid.domain.services

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.enums.SmsType
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.exception.InvalidMessageFormatException
import com.example.bingwahybrid.domain.exception.RecommendationExpiredException
import com.example.bingwahybrid.domain.exception.RecommendationTimedOutException
import com.example.bingwahybrid.domain.model.BingwaSokoniCommissionMessage
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.portal.TransactionRelay
import com.example.bingwahybrid.domain.portal.events.TransactionEvent
import com.example.bingwahybrid.domain.repository.BalanceRepository
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import com.example.bingwahybrid.domain.usecase.CreateSmsTransactionUseCase
import com.example.bingwahybrid.domain.usecase.DialUssdUseCase
import com.example.bingwahybrid.domain.usecase.ExtractMessageDetailsUseCase
import com.example.bingwahybrid.domain.usecase.GetLastTransactionForCustomerUseCase
import com.example.bingwahybrid.domain.usecase.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.usecase.RetryTransactionUseCase
import com.example.bingwahybrid.domain.usecase.SendAutoReplyMessageUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import com.example.bingwahybrid.domain.usecase.ValidateMessageUseCase
import com.example.bingwahybrid.domain.usecase.customer.SaveContactToPhoneBookUseCase
import com.example.bingwahybrid.domain.utils.getSmsType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

private const val TAG = "SmsProcessor"

class SmsProcessor @Inject constructor(
    private val validateMessageUseCase: ValidateMessageUseCase,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val extractMessageDetailsUseCase: ExtractMessageDetailsUseCase,
    private val offerRepository: OfferRepository,
    private val createSmsTransactionUseCase: CreateSmsTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
    private val sendAutoReplyMessageUseCase: SendAutoReplyMessageUseCase,
    private val getLastTransactionForCustomerUseCase: GetLastTransactionForCustomerUseCase,
    private val appControl: AppControl,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val balanceRepository: BalanceRepository,
    private val saveContactToPhoneBookUseCase: SaveContactToPhoneBookUseCase,
    private val retryTransactionUseCase: RetryTransactionUseCase,
    private val transactionRelay: TransactionRelay,
) {
    fun processMessage(message: String, sender: String, simSlot: Int, transactionId: UUID? = null) {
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

                val customer = getOrCreateCustomerUseCase(sms.senderPhone, sms.senderName)
                val offer = offerRepository.getOfferByPrice(sms.amount)
                val transaction = createSmsTransactionUseCase(customer, offer, sms)
                saveContactToPhoneBookUseCase(customer.phone)

                launch {
                    val event = TransactionEvent.New(transaction)
                    transactionRelay.send(event)
                }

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
            } catch (e: Exception) {
                Log.e(TAG, e.message.toString())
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
                val customer = getOrCreateCustomerUseCase(phoneNumber, "AlreadyRecommendedCustomer")
                val transaction = getLastTransactionForCustomerUseCase(customer) ?: return@launch

                if (transaction.status == TransactionStatus.FAILED || transaction.status == TransactionStatus.RESCHEDULED) {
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
                val transaction = getLastTransactionForCustomerUseCase(customer) ?: return@launch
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

                if (customerPhone.isEmpty()) {
                    Log.e(TAG, "Failed to extract customer phone from commission message")
                    return@launch
                }

                val customer = getOrCreateCustomerUseCase(customerPhone, customerPhone)
                val lastTransaction =
                    getLastTransactionForCustomerUseCase(customer) ?: return@launch

                if (lastTransaction.offer?.type != OfferType.DATA) {
                    return@launch
                }

                if (lastTransaction.status == TransactionStatus.FAILED || lastTransaction.status == TransactionStatus.RESCHEDULED) {
                    updateTransactionUseCase(
                        lastTransaction.copy(
                            status = TransactionStatus.SUCCESS,
                            responseMessage = "Transaction completed successfully via Bingwa Sokoni Commission",
                        )
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to process commission message", e)
            }
        }
    }
}