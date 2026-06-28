package com.example.bingwahybrid.infrastructure.sms.handlers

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
            name = name,
            source = CustomerSource.MpesaTransaction,
        )
}
