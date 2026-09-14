package com.onebingwa.app.sms.infrastructure.processor

import android.util.Log
import com.onebingwa.app.applifecycle.domain.interfaces.AppControl
import com.onebingwa.app.sms.domain.exceptions.UnmaskNumberException
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.exception.InvalidMessageFormatException
import com.onebingwa.app.domain.exception.RecommendationExpiredException
import com.onebingwa.app.domain.exception.RecommendationTimedOutException
import com.onebingwa.app.messaging.domain.usecase.SendSmsUseCase
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.offers.domain.usecase.ResolveOfferUseCase
import com.onebingwa.app.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.worker.domain.CONNECT_NAMESPACE
import com.onebingwa.app.worker.infrastructure.dto.ConnectIngestRequest
import com.onebingwa.app.transactions.domain.model.TransactionParty
import com.onebingwa.app.ports.inbound.TransactionsPort
import com.onebingwa.app.sms.domain.usecases.CreateSmsTransactionUseCase
import com.onebingwa.app.sms.domain.usecases.ExtractMessageDetailsUseCase
import com.onebingwa.app.sms.domain.usecases.ValidateMessageUseCase
import com.onebingwa.app.transactions.domain.usecases.RetryTransactionUseCase
import com.onebingwa.app.transactions.domain.usecases.UpdateTransactionUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "DefaultTransactionProcessor"

class DefaultSmsProcessor @Inject constructor(
    private val validateMessageUseCase: ValidateMessageUseCase,
    private val extractMessageDetailsUseCase: ExtractMessageDetailsUseCase,
    private val resolveOffer: ResolveOfferUseCase,
    private val createSmsTransactionUseCase: CreateSmsTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
    private val transactionRepository: TransactionsPort,
    private val appControl: AppControl,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val retryTransactionUseCase: RetryTransactionUseCase,
    private val sendSmsUseCase: SendSmsUseCase,
    private val apiService: ApiService,
    private val workerCredentials: WorkerCredentialPort,
) {

    fun process(
        message: String,
        sender: String,
        simSlot: Int,
        subscriptionId: Int? = null,
        namespace: String? = null,
        offerId: String? = null,
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                validateMessageUseCase(message, sender, simSlot)
                ingestConnectMessage(message)

                val sms = extractMessageDetailsUseCase(message)
                if (sms.senderPhone.isEmpty()) {
                    throw Exception("Cannot process message: sender phone is empty")
                }

                if ('*' in sms.senderPhone) {
                    throw UnmaskNumberException()
                }

                val customer = TransactionParty.of(sms.senderPhone, sms.senderName)
                val offer = resolveOffer(offerId, namespace)
                val transaction = createSmsTransactionUseCase(customer, offer, sms)

                if (appControl.appState.value == AppState.STATE_PAUSED) {
                    if (offer != null) {
                        updateTransactionUseCase(
                            transaction.copy(
                                responseMessage = "App processing has been paused",
                                status = TransactionStatus.PAUSED
                            )
                        )
                    }
                }

                if (appControl.appState.value == AppState.STATE_RUNNING) {
                    offer?.let {
                        dialUssdUseCase(transaction)
                    }
                }
            } catch (e: UnmaskNumberException) {
                processFailedToUnmaskTransaction(
                    message,
                    simSlot,
                    subscriptionId,
                    namespace,
                    offerId,
                )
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
                val phone = TransactionParty.of(phoneNumber).phone
                val transaction =
                    transactionRepository.getFirstBingwaTransactionTodayForCustomerPhone(phone)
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
                val phone = TransactionParty.of(phoneNumber).phone
                val transaction =
                    transactionRepository.getFirstBingwaTransactionTodayForCustomerPhone(phone)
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
        offerId: String?,
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val sms = extractMessageDetailsUseCase(message)
                val offer = resolveOffer(offerId, namespace)
                val transaction =
                    createSmsTransactionUseCase(TransactionParty.MASKED, offer, sms)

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

    private suspend fun ingestConnectMessage(message: String) {
        val connect = workerCredentials.getMembership(CONNECT_NAMESPACE) ?: return
        if (connect.credential.isBlank()) return
        runCatching {
            apiService.ingestConnectTransaction(
                clusterId = CONNECT_NAMESPACE,
                body = ConnectIngestRequest(message = message),
            )
        }.onFailure { error ->
            Log.w(TAG, "Connect ingest failed", error)
        }
    }
}
