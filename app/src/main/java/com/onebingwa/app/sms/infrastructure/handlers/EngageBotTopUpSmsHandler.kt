package com.onebingwa.app.sms.infrastructure.handlers

import com.onebingwa.app.sms.domain.exceptions.UnmaskNumberException
import com.onebingwa.app.engagebot.domain.port.inbound.EngageBotSessionPort
import com.onebingwa.app.engagebot.domain.model.EngageBotSession
import com.onebingwa.app.engagebot.domain.model.isTopUpSession
import com.onebingwa.app.domain.exception.InvalidMessageFormatException
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.sms.domain.handler.PrioritizedSmsHandler
import com.onebingwa.app.sms.domain.model.SmsContext
import com.onebingwa.app.sms.domain.usecases.ExtractMessageDetailsUseCase
import com.onebingwa.app.sms.domain.usecases.ValidateMessageUseCase
import com.onebingwa.app.transactions.domain.model.TransactionParty
import javax.inject.Inject

class EngageBotTopUpSmsHandler @Inject constructor(
    private val validateMessageUseCase: ValidateMessageUseCase,
    private val extractMessageDetailsUseCase: ExtractMessageDetailsUseCase,
    private val engageBotSessionLifecycle: EngageBotSessionPort,
    private val offerRepository: OfferStorePort,
) : PrioritizedSmsHandler {

    override val priority: Int = 110

    override suspend fun canHandle(context: SmsContext): Boolean {
        return try {
            val sms = extractMessageDetailsUseCase(context.message)
            if (sms.senderPhone.isEmpty()) return false
            if ('*' in sms.senderPhone) throw UnmaskNumberException()

            val customer = TransactionParty.of(sms.senderPhone, sms.senderName)
            val session = engageBotSessionLifecycle.getActiveSession(customer) ?: return false
            session.isTopUpSession(sms.amount, offerRepository)
        } catch (_: UnmaskNumberException) {
            false
        } catch (_: InvalidMessageFormatException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    override suspend fun handle(context: SmsContext) {
        try {
            validateMessageUseCase(context.message, context.sender, context.simSlot)

            val sms = extractMessageDetailsUseCase(context.message)
            if (sms.senderPhone.isEmpty()) return

            val session = loadTopUpSession(sms.senderPhone, sms.senderName, sms.amount) ?: return

            engageBotSessionLifecycle.processTopUpPayment(
                customer = session.customer,
                paidAmount = sms.amount,
                sms = sms,
            )
        } catch (_: Exception) {
        }
    }

    private suspend fun loadTopUpSession(
        senderPhone: String,
        senderName: String,
        incomingAmount: Int,
    ): EngageBotSession? {
        val customer = TransactionParty.of(senderPhone, senderName)
        val session = engageBotSessionLifecycle.getActiveSession(customer) ?: return null
        return session.takeIf { it.isTopUpSession(incomingAmount, offerRepository) }
    }
}
