package com.onebingwa.app.sms.infrastructure.processor

import android.util.Log
import com.onebingwa.app.applifecycle.domain.interfaces.AppControl
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.exception.InvalidMessageFormatException
import com.onebingwa.app.domain.exception.RecommendationExpiredException
import com.onebingwa.app.domain.exception.RecommendationTimedOutException
import com.onebingwa.app.messaging.domain.usecase.SendSmsUseCase
import com.onebingwa.app.offers.domain.usecase.ResolveOfferUseCase
import com.onebingwa.app.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.sms.domain.exceptions.UnmaskNumberException
import com.onebingwa.app.sms.domain.usecases.CreateSmsTransactionUseCase
import com.onebingwa.app.sms.domain.usecases.ExtractMessageDetailsUseCase
import com.onebingwa.app.sms.domain.usecases.ValidateMessageUseCase
import com.onebingwa.app.transactions.domain.usecases.UpdateTransactionUseCase
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import com.onebingwa.app.worker.domain.CONNECT_NAMESPACE
import com.onebingwa.app.worker.infrastructure.dto.ConnectIngestRequest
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
    private val appControl: AppControl,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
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

                val partition = namespace?.takeIf { it.isNotBlank() }
                    ?: throw Exception("Cannot process message: namespace (cluster_id) is required")
                val offer = resolveOffer(offerId, partition)
                val transaction = createSmsTransactionUseCase(partition, offer, sms)

                if (appControl.appState.value == AppState.STATE_PAUSED) {
                    if (offer != null) {
                        updateTransactionUseCase(
                            transaction.copy(
                                responseMessage = "App processing has been paused",
                                status = TransactionStatus.PAUSED,
                            ),
                        )
                    }
                }

                if (appControl.appState.value == AppState.STATE_RUNNING) {
                    offer?.let {
                        dialUssdUseCase(
                            transaction,
                            phone = sms.senderPhone,
                            amount = sms.amount.takeIf { it > 0 },
                        )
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
                Log.i(TAG, "Recommendation timed out for ${e.phoneNumber}")
            } catch (e: RecommendationExpiredException) {
                Log.i(TAG, "Recommendation expired for ${e.phoneNumber}")
            } catch (e: InvalidMessageFormatException) {
                println("Invalid message format: ${e.message}")
            } catch (e: Exception) {
                Log.e(TAG, e.message, e)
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
                val partition = namespace?.takeIf { it.isNotBlank() } ?: return@launch
                val sms = extractMessageDetailsUseCase(message)
                val offer = resolveOffer(offerId, partition)
                val transaction = createSmsTransactionUseCase(partition, offer, sms)

                sendSmsUseCase("334", message, simSlot = simSlot, subscriptionId = subscriptionId)

                updateTransactionUseCase(
                    transaction.copy(
                        responseMessage = "Failed to unmask number for this transaction",
                        status = TransactionStatus.FAILED,
                    ),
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
