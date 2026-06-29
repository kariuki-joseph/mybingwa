package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.engine.FormatUssdUseCase
import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.enums.ProcessingMode
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.offers.repository.OfferVerificationRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.ussd.repository.OfferSession
import com.example.bingwahybrid.domain.ussd.repository.UssdSessionManager
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

class PreDialHandler @Inject constructor(
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val formatUssdUseCase: FormatUssdUseCase,
    private val ussdSessionManager: UssdSessionManager,
    private val offerVerificationRepository: OfferVerificationRepository,
    private val offerSession: OfferSession,
    private val settingsRepository: SettingsRepository
) : TransactionHandler {
    private val scope = CoroutineScope(Dispatchers.IO)

    override suspend fun handle(
        context: TransactionContext,
        chain: HandlerChain,
    ): TransactionContext? {

        val ussdCode = context.transaction.let {
            formatUssdUseCase(
                it.offer?.ussdCode ?: "",
                it.customer.phone,
                it.amount
            )
        }

        val updatedTransaction = context.transaction.copy(
            status = TransactionStatus.PROCESSING
        )

        ussdSessionManager.resetSession()
        ussdSessionManager.setCurrentTransaction(context.transaction)

        scope.launch {
            updateTransactionUseCase(updatedTransaction, persistResponse = false)

            val offer = context.transaction.offer
            val isAdvancedMode = settingsRepository.processingMode.value == ProcessingMode.ADVANCED

            if (offer != null && offer.isVerified && isAdvancedMode) {
                val verificationInfo = offerVerificationRepository.findByOfferId(offer.id)
                verificationInfo?.let { offerSession.start(it.steps) }
            } else {
                offerSession.clear()
            }
        }

        return context.copy(
            transaction = updatedTransaction,
            ussdCode = ussdCode
        )
    }
}
