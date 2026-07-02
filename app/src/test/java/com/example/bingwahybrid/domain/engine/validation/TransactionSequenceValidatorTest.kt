package com.example.bingwahybrid.domain.engine.validation

import com.example.bingwahybrid.domain.engine.validation.enums.ValidationResult
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.transactions.guards.TransactionStatusTransitionPolicy
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import com.example.bingwahybrid.testutil.fixtures.OfferFixtures
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionSequenceValidatorTest {

    private val transactionRepository = mockk<TransactionRepository>()
    private val validator = TransactionSequenceValidator(
        TransactionStatusTransitionPolicy(transactionRepository),
    )

    @Test
    fun `rejects dial when history has success for same transaction and offer`() = runTest {
        val offer = OfferFixtures.dataOffer()
        val transaction = CommonFixtures.transaction(
            status = TransactionStatus.SCHEDULED,
            offer = offer,
        )
        coEvery {
            transactionRepository.hasSuccessfulHistoryForOffer(transaction.id, offer.id)
        } returns true

        val result = validator.validate(transaction)

        assertTrue(result is ValidationResult.Failure)
        assertEquals(
            TransactionStatus.SUCCESS,
            (result as ValidationResult.Failure).status,
        )
    }

    @Test
    fun `allows dial when history has no success for same transaction and offer`() = runTest {
        val offer = OfferFixtures.dataOffer()
        val transaction = CommonFixtures.transaction(
            status = TransactionStatus.FAILED,
            offer = offer,
        )
        coEvery {
            transactionRepository.hasSuccessfulHistoryForOffer(transaction.id, offer.id)
        } returns false

        val result = validator.validate(transaction)

        assertTrue(result is ValidationResult.Success)
    }

    @Test
    fun `allows dial when history has success for a different offer on same transaction`() = runTest {
        val currentOffer = OfferFixtures.dataOffer()
        val transaction = CommonFixtures.transaction(
            status = TransactionStatus.SCHEDULED,
            offer = currentOffer,
        )
        coEvery {
            transactionRepository.hasSuccessfulHistoryForOffer(transaction.id, currentOffer.id)
        } returns false

        val result = validator.validate(transaction)

        assertTrue(result is ValidationResult.Success)
    }

    @Test
    fun `allows dial when transaction has no offer`() = runTest {
        val transaction = CommonFixtures.transaction(
            status = TransactionStatus.SCHEDULED,
            offer = null,
        )

        val result = validator.validate(transaction)

        assertTrue(result is ValidationResult.Success)
    }
}
