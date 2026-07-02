package com.example.bingwahybrid.domain.transactions.usecases

import com.example.bingwahybrid.domain.transactions.usecases.UpdateTransactionUseCase
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import com.example.bingwahybrid.testutil.fixtures.OfferFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class UpdateTransactionUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: UpdateTransactionUseCase

    @Test
    fun `updates transaction fields and relays status change`() = runTest {
        val transaction = CommonFixtures.transaction(status = TransactionStatus.PROCESSING)

        useCase(transaction)

        coVerify(exactly = 1) {
            TestFakes.transactionRepository.updateTransactionFields(
                transactionId = transaction.id,
                status = TransactionStatus.PROCESSING,
                responseMessage = transaction.responseMessage.trim().takeIf { it.isNotBlank() },
                internalRetries = transaction.internalRetries,
                externalRetries = transaction.externalRetries,
            )
        }
    }

    @Test
    fun `removes ongoing transaction when status is terminal`() = runTest {
        val transaction = CommonFixtures.transaction(status = TransactionStatus.SUCCESS)
        TestFakes.ongoingTransactionsRepository.add(transaction)

        useCase(transaction)

        assertFalse(TestFakes.ongoingTransactionsRepository.contains(transaction.id))
    }

    @Test
    fun `does not remove ongoing transaction for in-flight status`() = runTest {
        val transaction = CommonFixtures.transaction(status = TransactionStatus.PROCESSING)
        TestFakes.ongoingTransactionsRepository.add(transaction)

        useCase(transaction)

        assertTrue(TestFakes.ongoingTransactionsRepository.contains(transaction.id))
    }

    @Test
    fun `increments airtime usage when transaction succeeds`() = runTest {
        val transaction = CommonFixtures.transaction(status = TransactionStatus.SUCCESS)

        useCase(transaction)

        coVerify(exactly = 1) { TestFakes.statisticsRepository.addAirtimeUsedToday(transaction.offer!!.price.toDouble()) }
    }

    @Test
    fun `skips airtime usage increment for balance check transactions`() = runTest {
        val transaction = CommonFixtures.transaction(
            status = TransactionStatus.SUCCESS,
            type = TransactionType.AIRTIME_BALANCE_CHECK,
        )

        useCase(transaction)

        coVerify(exactly = 0) { TestFakes.statisticsRepository.addAirtimeUsedToday(any()) }
    }

    @Test
    fun `blocks non-success update when history has success for same offer`() = runTest {
        val offer = OfferFixtures.dataOffer()
        val transaction = CommonFixtures.transaction(
            status = TransactionStatus.FAILED,
            offer = offer,
        )
        coEvery {
            TestFakes.transactionRepository.hasSuccessfulHistoryForOffer(transaction.id, offer.id)
        } returns true

        useCase(transaction)

        coVerify(exactly = 0) {
            TestFakes.transactionRepository.updateTransactionFields(any(), any(), any(), any(), any())
        }
        coVerify(exactly = 0) { TestFakes.transactionRelay.send(any()) }
    }

    @Test
    fun `allows success update when history has success for same offer`() = runTest {
        val offer = OfferFixtures.dataOffer()
        val transaction = CommonFixtures.transaction(
            status = TransactionStatus.SUCCESS,
            offer = offer,
        )
        coEvery {
            TestFakes.transactionRepository.hasSuccessfulHistoryForOffer(transaction.id, offer.id)
        } returns true

        useCase(transaction)

        coVerify(exactly = 1) {
            TestFakes.transactionRepository.updateTransactionFields(
                transactionId = transaction.id,
                status = TransactionStatus.SUCCESS,
                responseMessage = transaction.responseMessage.trim().takeIf { it.isNotBlank() },
                internalRetries = transaction.internalRetries,
                externalRetries = transaction.externalRetries,
            )
        }
    }

    @Test
    fun `allows non-success update when history has success for different offer`() = runTest {
        val offer = OfferFixtures.dataOffer()
        val transaction = CommonFixtures.transaction(
            status = TransactionStatus.SCHEDULED,
            offer = offer,
        )
        coEvery {
            TestFakes.transactionRepository.hasSuccessfulHistoryForOffer(transaction.id, offer.id)
        } returns false

        useCase(transaction)

        coVerify(exactly = 1) {
            TestFakes.transactionRepository.updateTransactionFields(
                transactionId = transaction.id,
                status = TransactionStatus.SCHEDULED,
                responseMessage = transaction.responseMessage.trim().takeIf { it.isNotBlank() },
                internalRetries = transaction.internalRetries,
                externalRetries = transaction.externalRetries,
            )
        }
    }
}
