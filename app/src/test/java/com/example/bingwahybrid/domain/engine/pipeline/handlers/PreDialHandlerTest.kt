package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.engine.FormatUssdUseCase
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.offers.repository.OfferVerificationRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.transactions.guards.TransactionStatusTransitionPolicy
import com.example.bingwahybrid.domain.transactions.repository.OngoingTransactionsRepository
import com.example.bingwahybrid.domain.transactions.usecases.UpdateTransactionUseCase
import com.example.bingwahybrid.domain.ussd.repository.OfferSession
import com.example.bingwahybrid.domain.ussd.repository.UssdSessionManager
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import com.example.bingwahybrid.testutil.fixtures.OfferFixtures
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PreDialHandlerTest {

    private val updateTransactionUseCase = mockk<UpdateTransactionUseCase>(relaxed = true)
    private val ongoingTransactionsRepository = mockk<OngoingTransactionsRepository>(relaxed = true)
    private val transactionRepository = mockk<com.example.bingwahybrid.domain.transactions.repository.TransactionRepository>()
    private val transitionPolicy = TransactionStatusTransitionPolicy(transactionRepository)
    private val formatUssdUseCase = mockk<FormatUssdUseCase>()
    private val ussdSessionManager = mockk<UssdSessionManager>(relaxed = true)
    private val offerVerificationRepository = mockk<OfferVerificationRepository>(relaxed = true)
    private val offerSession = mockk<OfferSession>(relaxed = true)
    private val settingsRepository = mockk<SettingsRepository>(relaxed = true)
    private val chain = mockk<HandlerChain>(relaxed = true)

    private val handler = PreDialHandler(
        updateTransactionUseCase = updateTransactionUseCase,
        ongoingTransactionsRepository = ongoingTransactionsRepository,
        transitionPolicy = transitionPolicy,
        formatUssdUseCase = formatUssdUseCase,
        ussdSessionManager = ussdSessionManager,
        offerVerificationRepository = offerVerificationRepository,
        offerSession = offerSession,
        settingsRepository = settingsRepository,
    )

    @Test
    fun `stops pipeline when history already has success for same offer`() = runTest {
        val offer = OfferFixtures.dataOffer()
        val transaction = CommonFixtures.transaction(
            status = TransactionStatus.SCHEDULED,
            offer = offer,
        )
        coEvery {
            transactionRepository.hasSuccessfulHistoryForOffer(transaction.id, offer.id)
        } returns true

        val result = handler.handle(TransactionContext(transaction), chain)

        assertNotNull(result)
        assertTrue(result!!.stopPipeline)
        assertFalse(result.shouldSendAutoReply)
        coVerify(exactly = 1) {
            ongoingTransactionsRepository.remove(transaction.id)
        }
        coVerify(exactly = 0) {
            updateTransactionUseCase(any(), any())
        }
        coVerify(exactly = 0) {
            formatUssdUseCase(any(), any(), any())
        }
        coVerify(exactly = 0) {
            ussdSessionManager.setCurrentTransaction(any())
        }
    }

    @Test
    fun `continues pipeline when history has no success for offer`() = runTest {
        val offer = OfferFixtures.dataOffer()
        val transaction = CommonFixtures.transaction(
            status = TransactionStatus.SCHEDULED,
            offer = offer,
        )
        coEvery {
            transactionRepository.hasSuccessfulHistoryForOffer(transaction.id, offer.id)
        } returns false
        every { formatUssdUseCase(any(), any(), any()) } returns "*123#"

        val result = handler.handle(TransactionContext(transaction), chain)

        assertNotNull(result)
        assertFalse(result!!.stopPipeline)
        coVerify(exactly = 1) {
            updateTransactionUseCase(
                transaction.copy(status = TransactionStatus.PROCESSING),
                persistResponse = false,
            )
        }
    }
}
