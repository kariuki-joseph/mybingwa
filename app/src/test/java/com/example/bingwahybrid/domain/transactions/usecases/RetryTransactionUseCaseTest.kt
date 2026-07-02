package com.example.bingwahybrid.domain.transactions.usecases

import com.example.bingwahybrid.domain.transactions.usecases.RetryTransactionUseCase
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import com.example.bingwahybrid.testutil.fixtures.OfferFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class RetryTransactionUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: RetryTransactionUseCase

    @Test
    fun `resets retries and schedules transaction again`() = runTest {
        val transaction = CommonFixtures.transaction(
            status = TransactionStatus.FAILED,
            offer = OfferFixtures.dataOffer(),
        ).copy(internalRetries = 2, externalRetries = 1)
        TestFakes.ongoingTransactionsRepository.add(transaction)

        runCatching { useCase(transaction) }

        coVerify(exactly = 1) {
            TestFakes.transactionRepository.updateTransactionFields(
                transactionId = transaction.id,
                status = TransactionStatus.SCHEDULED,
                responseMessage = null,
                internalRetries = 0,
                externalRetries = 0,
            )
        }
        assertFalse(TestFakes.ongoingTransactionsRepository.contains(transaction.id))
        assertTrue(TestFakes.ongoingTransactionsRepository.snapshotQueued().isEmpty())
    }

    @Test
    fun `throws when offer is missing`() = runTest {
        val transaction = CommonFixtures.transaction(offer = null)

        val result = runCatching { useCase(transaction) }

        assertTrue(result.isFailure)
        assertEquals("Offer is empty. Could not retry transaction", result.exceptionOrNull()?.message)
    }
}
