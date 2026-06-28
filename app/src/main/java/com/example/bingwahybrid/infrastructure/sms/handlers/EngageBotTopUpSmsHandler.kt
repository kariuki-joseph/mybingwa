package com.example.bingwahybrid.infrastructure.sms.handlers

import android.util.Log
import com.example.bingwahybrid.domain.customers.enums.CustomerSource
import com.example.bingwahybrid.domain.customers.exceptions.UnmaskNumberException
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.example.bingwahybrid.domain.engagebot.model.EngageBotSession
import com.example.bingwahybrid.domain.engagebot.model.isTopUpSession
import com.example.bingwahybrid.domain.exception.InvalidMessageFormatException
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.sms.handler.PrioritizedSmsHandler
import com.example.bingwahybrid.domain.sms.model.SmsContext
import com.example.bingwahybrid.domain.sms.usecases.ExtractMessageDetailsUseCase
import com.example.bingwahybrid.domain.sms.usecases.ValidateMessageUseCase
import javax.inject.Inject

private const val TAG = "EngageBotTopUpSmsHandler"

class EngageBotTopUpSmsHandler @Inject constructor(
    private val validateMessageUseCase: ValidateMessageUseCase,
    private val extractMessageDetailsUseCase: ExtractMessageDetailsUseCase,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val engageBotSessionLifecycle: EngageBotSessionLifecycle,
    private val offerRepository: OfferRepository,
) : PrioritizedSmsHandler {

    override val priority: Int = 110

    override suspend fun canHandle(context: SmsContext): Boolean {
        return try {
            if (context.isReplay) return false
            val sms = extractMessageDetailsUseCase(context.message)
            if (sms.senderPhone.isEmpty()) {
                logSkipped(
                    reason = "empty_sender_phone",
                    details = "amount=${sms.amount} mpesaCode=${sms.mpesaCode} sender=${context.sender}",
                )
                return false
            }

            val customer = resolveCustomer(sms.senderPhone, sms.senderName)
            Log.d(
                TAG,
                "evaluating top-up eligibility senderPhone=${sms.senderPhone} " +
                        "resolvedPhone=${customer.phone} customerId=${customer.engageBotSessionId()} " +
                        "amount=${sms.amount} mpesaCode=${sms.mpesaCode} simSlot=${context.simSlot}",
            )

            val session = engageBotSessionLifecycle.getActiveSession(customer)
            if (session == null) {
                logSkipped(
                    reason = "no_active_session",
                    details = "customerId=${customer.engageBotSessionId()} " +
                            "resolvedPhone=${customer.phone} amount=${sms.amount} mpesaCode=${sms.mpesaCode}",
                )
                return false
            }

            if (!session.isTopUpSession(sms.amount, offerRepository)) {
                val matchedTotal = session.engagedAmount + sms.amount
                logSkipped(
                    reason = "not_top_up_session",
                    details = buildString {
                        append("customerId=${customer.engageBotSessionId()} ")
                        append("transactionId=${session.transaction.id} ")
                        append("engagedAmount=${session.engagedAmount} ")
                        append("incomingAmount=${sms.amount} ")
                        append("combinedTotal=$matchedTotal ")
                        append("offerPrice=${session.transaction.offer?.price} ")
                        append("offerName=${session.transaction.offer?.name}")
                    },
                )
                return false
            }

            Log.i(
                TAG,
                "canHandle=true customerId=${customer.engageBotSessionId()} " +
                        "transactionId=${session.transaction.id} " +
                        "transactionAmount=${session.transaction.amount} incomingAmount=${sms.amount} " +
                        "combinedTotal=${session.transaction.amount + sms.amount} mpesaCode=${sms.mpesaCode}",
            )
            true
        } catch (_: UnmaskNumberException) {
            logSkipped(
                reason = "unmask_number_required",
                details = "masked sender could not be matched to an existing customer",
            )
            false
        } catch (e: InvalidMessageFormatException) {
            logSkipped(
                reason = "invalid_message_format",
                details = e.message ?: "unknown",
                throwable = e
            )
            false
        } catch (e: Exception) {
            logSkipped(
                reason = "evaluation_failed",
                details = e.message ?: "unknown",
                throwable = e
            )
            false
        }
    }

    override suspend fun handle(context: SmsContext) {
        try {
            validateMessageUseCase(context.message, context.sender, context.simSlot)

            val sms = extractMessageDetailsUseCase(context.message)
            if (sms.senderPhone.isEmpty()) {
                Log.w(
                    TAG,
                    "handle aborted: extracted sender phone is empty mpesaCode=${sms.mpesaCode}"
                )
                return
            }

            val session = loadTopUpSession(sms.senderPhone, sms.senderName, sms.amount)
            if (session == null) {
                Log.w(
                    TAG,
                    "handle aborted: no active top-up session after canHandle " +
                            "senderPhone=${sms.senderPhone} amount=${sms.amount} mpesaCode=${sms.mpesaCode}",
                )
                return
            }

            val customerId = session.customer.engageBotSessionId()
            Log.i(
                TAG,
                "processing top-up payment customerId=$customerId transactionId=${session.transaction.id} " +
                        "transactionAmount=${session.transaction.amount} paidAmount=${sms.amount} " +
                        "combinedTotal=${session.transaction.amount + sms.amount} mpesaCode=${sms.mpesaCode}",
            )

            val processed = engageBotSessionLifecycle.processTopUpPayment(
                customer = session.customer,
                paidAmount = sms.amount,
                sms = sms,
            )
            if (processed) {
                Log.i(
                    TAG,
                    "top-up payment applied customerId=$customerId transactionId=${session.transaction.id} " +
                            "paidAmount=${sms.amount} mpesaCode=${sms.mpesaCode}",
                )
            } else {
                Log.w(
                    TAG,
                    "top-up payment rejected customerId=$customerId transactionId=${session.transaction.id} " +
                            "paidAmount=${sms.amount} transactionAmount=${session.transaction.amount} " +
                            "combinedTotal=${session.transaction.amount + sms.amount} mpesaCode=${sms.mpesaCode} " +
                            "(combined total does not match any offer)",
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "handle failed: ${e.message}", e)
        }
    }

    private suspend fun loadTopUpSession(
        senderPhone: String,
        senderName: String,
        incomingAmount: Int,
    ): EngageBotSession? {
        val customer = resolveCustomer(senderPhone, senderName)
        val session = engageBotSessionLifecycle.getActiveSession(customer) ?: return null
        return session.takeIf { it.isTopUpSession(incomingAmount, offerRepository) }
    }

    private suspend fun resolveCustomer(phone: String, name: String) =
        getOrCreateCustomerUseCase(
            phone = phone,
            name = name,
            source = CustomerSource.MpesaTransaction,
        )

    private fun logSkipped(reason: String, details: String, throwable: Throwable? = null) {
        val message = "canHandle=false reason=$reason $details"
        if (throwable == null) {
            Log.w(TAG, message)
        } else {
            Log.w(TAG, message, throwable)
        }
    }
}
