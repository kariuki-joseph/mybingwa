package com.onebingwa.app.infrastructure.sms.handlers

import com.onebingwa.app.domain.customers.enums.CustomerSource
import com.onebingwa.app.domain.customers.exceptions.UnmaskNumberException
import com.onebingwa.app.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.onebingwa.app.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.onebingwa.app.domain.engagebot.model.EngageBotSession
import com.onebingwa.app.domain.engagebot.model.isTopUpSession
import com.onebingwa.app.domain.exception.InvalidMessageFormatException
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.domain.sms.handler.PrioritizedSmsHandler
import com.onebingwa.app.domain.sms.model.SmsContext
import com.onebingwa.app.domain.sms.usecases.ExtractMessageDetailsUseCase
import com.onebingwa.app.domain.sms.usecases.ValidateMessageUseCase
import javax.inject.Inject

private const val TAG = "EngageBotTopUpSmsHandler"

class EngageBotTopUpSmsHandler @Inject constructor(
    private val validateMessageUseCase: ValidateMessageUseCase,
    private val extractMessageDetailsUseCase: ExtractMessageDetailsUseCase,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val engageBotSessionLifecycle: EngageBotSessionLifecycle,
    private val offerRepository: OfferStorePort,
) : PrioritizedSmsHandler {

    override val priority: Int = 110

    override suspend fun canHandle(context: SmsContext): Boolean {
        return try {
            val sms = extractMessageDetailsUseCase(context.message)
            if (sms.senderPhone.isEmpty()) return false

            val customer = resolveCustomer(sms.senderPhone, sms.senderName)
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
        val customer = resolveCustomer(senderPhone, senderName)
        val session = engageBotSessionLifecycle.getActiveSession(customer) ?: return null
        return session.takeIf { it.isTopUpSession(incomingAmount, offerRepository) }
    }

    private suspend fun resolveCustomer(phone: String, name: String) =
        getOrCreateCustomerUseCase(
            phone = phone,
            name = name
        )
}
