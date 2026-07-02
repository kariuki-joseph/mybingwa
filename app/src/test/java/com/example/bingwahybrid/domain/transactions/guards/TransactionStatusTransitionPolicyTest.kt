package com.example.bingwahybrid.domain.transactions.guards

import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import com.example.bingwahybrid.testutil.fixtures.OfferFixtures
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class TransactionStatusTransitionPolicyTest {

    private val transactionRepository = mockk<TransactionRepository>()
    private val policy = TransactionStatusTransitionPolicy(transactionRepository)
    private val transactionId = UUID.randomUUID()
    private val offerId = OfferFixtures.dataOffer().id

    @Test
    fun `blocks non-success target when history has success for same offer`() = runTest {
        coEvery {
            transactionRepository.hasSuccessfulHistoryForOffer(transactionId, offerId)
        } returns true

        assertFalse(
            policy.isTransitionAllowed(transactionId, offerId, TransactionStatus.PROCESSING),
        )
        assertFalse(
            policy.isTransitionAllowed(transactionId, offerId, TransactionStatus.SCHEDULED),
        )
        assertFalse(
            policy.isTransitionAllowed(transactionId, offerId, TransactionStatus.FAILED),
        )
    }

    @Test
    fun `allows success target even when history has success`() = runTest {
        coEvery {
            transactionRepository.hasSuccessfulHistoryForOffer(transactionId, offerId)
        } returns true

        assertTrue(
            policy.isTransitionAllowed(transactionId, offerId, TransactionStatus.SUCCESS),
        )
        assertTrue(
            policy.isTransitionAllowed(
                transactionId,
                offerId,
                TransactionStatus.PENDING_AWAITING_COMMISSION,
            ),
        )
    }

    @Test
    fun `allows non-success target when history has no success`() = runTest {
        coEvery {
            transactionRepository.hasSuccessfulHistoryForOffer(transactionId, offerId)
        } returns false

        assertTrue(
            policy.isTransitionAllowed(transactionId, offerId, TransactionStatus.PROCESSING),
        )
    }

    @Test
    fun `allows update when offer is missing`() = runTest {
        assertTrue(
            policy.isTransitionAllowed(transactionId, offerId = null, TransactionStatus.FAILED),
        )
    }

    @Test
    fun `blocks processing when history has success for same offer`() = runTest {
        val offer = OfferFixtures.dataOffer()
        val transaction = CommonFixtures.transaction(
            status = TransactionStatus.SCHEDULED,
            offer = offer,
        )
        coEvery {
            transactionRepository.hasSuccessfulHistoryForOffer(transaction.id, offer.id)
        } returns true

        assertFalse(
            policy.isTransitionAllowed(
                transactionId = transaction.id,
                offerId = offer.id,
                targetStatus = TransactionStatus.PROCESSING,
            ),
        )
    }
}
