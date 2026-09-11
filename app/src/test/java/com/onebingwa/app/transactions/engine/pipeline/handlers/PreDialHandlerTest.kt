package com.onebingwa.app.transactions.engine.pipeline.handlers

import com.onebingwa.app.transactions.engine.FormatUssdUseCase
import com.onebingwa.app.transactions.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.domain.model.TransactionContext
import com.onebingwa.app.offers.domain.port.outbound.OfferVerificationPort
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.transactions.domain.guards.TransactionStatusTransitionPolicy
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.usecases.UpdateTransactionUseCase
import com.onebingwa.app.transactions.ussd.domain.repository.OfferSession
import com.onebingwa.app.transactions.ussd.domain.repository.UssdSessionManager
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import com.onebingwa.app.testutil.fixtures.OfferFixtures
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
    private val transactionRepository = mockk<com.onebingwa.app.transactions.domain.repository.TransactionRepository>()
    private val transitionPolicy = TransactionStatusTransitionPolicy(transactionRepository)
    private val formatUssdUseCase = mockk<FormatUssdUseCase>()
    private val ussdSessionManager = mockk<UssdSessionManager>(relaxed = true)
    private val offerVerificationRepository = mockk<OfferVerificationPort>(relaxed = true)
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
