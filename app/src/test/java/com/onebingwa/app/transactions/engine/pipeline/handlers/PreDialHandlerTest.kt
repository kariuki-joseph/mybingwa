package com.onebingwa.app.transactions.engine.pipeline.handlers

import com.onebingwa.app.transactions.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.application.ports.outbound.ActiveJobLeasePort
import com.onebingwa.app.transactions.application.ports.outbound.LostLeaseAbandonPort
import com.onebingwa.app.transactions.application.ports.outbound.StaleAssignmentException
import com.onebingwa.app.transactions.domain.model.JobLease
import com.onebingwa.app.transactions.domain.model.TransactionContext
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PreDialHandlerTest {

    private val updateTransactionUseCase = mockk<UpdateTransactionUseCase>(relaxed = true)
    private val ongoingTransactionsRepository = mockk<OngoingTransactionsRepository>(relaxed = true)
    private val transactionRepository = mockk<com.onebingwa.app.transactions.domain.repository.TransactionRepository>()
    private val transitionPolicy = TransactionStatusTransitionPolicy(transactionRepository)
    private val ussdSessionManager = mockk<UssdSessionManager>(relaxed = true)
    private val offerSession = mockk<OfferSession>(relaxed = true)
    private val settingsRepository = mockk<SettingsRepository>(relaxed = true)
    private val activeJobLease = mockk<ActiveJobLeasePort>(relaxed = true)
    private val abandonLostLease = mockk<LostLeaseAbandonPort>(relaxed = true)
    private val chain = mockk<HandlerChain>(relaxed = true)

    private val handler = PreDialHandler(
        updateTransactionUseCase = updateTransactionUseCase,
        ongoingTransactionsRepository = ongoingTransactionsRepository,
        transitionPolicy = transitionPolicy,
        ussdSessionManager = ussdSessionManager,
        offerSession = offerSession,
        settingsRepository = settingsRepository,
        activeJobLease = activeJobLease,
        abandonLostLease = abandonLostLease,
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
        every { activeJobLease.leaseFor(transaction.id) } returns null

        val result = handler.handle(TransactionContext(transaction), chain)

        assertNotNull(result)
        assertFalse(result!!.stopPipeline)
        assertEquals(offer.ussdCode, result.ussdCode)
        coVerify(exactly = 1) {
            updateTransactionUseCase(
                transaction.copy(status = TransactionStatus.PROCESSING),
                persistResponse = false,
            )
        }
        coVerify(exactly = 0) { activeJobLease.renewActive() }
    }

    @Test
    fun `renews lease before arming session when job holds commandId fencing token`() = runTest {
        val offer = OfferFixtures.dataOffer()
        val transaction = CommonFixtures.transaction(
            status = TransactionStatus.SCHEDULED,
            offer = offer,
        )
        coEvery {
            transactionRepository.hasSuccessfulHistoryForOffer(transaction.id, offer.id)
        } returns false
        every { activeJobLease.leaseFor(transaction.id) } returns JobLease.create(
            commandId = "cmd-1",
            fencingToken = 3,
            leaseTtlSeconds = 40,
            localTransactionId = transaction.id,
        )
        coEvery { activeJobLease.renewActive() } returns Unit

        val result = handler.handle(TransactionContext(transaction), chain)

        assertFalse(result!!.stopPipeline)
        coVerify(exactly = 1) { activeJobLease.renewActive() }
        coVerify(exactly = 0) { abandonLostLease.abandon(any()) }
        coVerify(exactly = 1) { ussdSessionManager.setCurrentTransaction(transaction) }
    }

    @Test
    fun `abandons and stops when lease renew is stale`() = runTest {
        val offer = OfferFixtures.dataOffer()
        val transaction = CommonFixtures.transaction(
            status = TransactionStatus.SCHEDULED,
            offer = offer,
        )
        coEvery {
            transactionRepository.hasSuccessfulHistoryForOffer(transaction.id, offer.id)
        } returns false
        every { activeJobLease.leaseFor(transaction.id) } returns JobLease.create(
            commandId = "cmd-1",
            fencingToken = 3,
            leaseTtlSeconds = 40,
            localTransactionId = transaction.id,
        )
        coEvery { activeJobLease.renewActive() } throws StaleAssignmentException("cmd-1", 409)

        val result = handler.handle(TransactionContext(transaction), chain)

        assertTrue(result!!.stopPipeline)
        assertEquals(LostLeaseAbandonPort.MESSAGE, result.stopReason)
        coVerify(exactly = 1) { abandonLostLease.abandon("cmd-1") }
        coVerify(exactly = 0) { ussdSessionManager.setCurrentTransaction(any()) }
        coVerify(exactly = 0) { updateTransactionUseCase(any(), any()) }
    }
}
