package com.example.bingwahybrid.domain.transactions.usecases

import com.example.bingwahybrid.domain.transactions.usecases.MarkTransactionAsSuccessfulUseCase
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class MarkTransactionAsSuccessfulUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: MarkTransactionAsSuccessfulUseCase

    @Test
    fun `no-ops when transaction is already successful`() = runTest {
        val transaction = CommonFixtures.transaction(status = TransactionStatus.SUCCESS)

        useCase(transaction)

        coVerify(exactly = 0) { TestFakes.transactionRepository.updateTransactionFields(any(), any(), any(), any(), any()) }
    }

    @Test
    fun `clears ongoing transaction before marking success`() = runTest {
        val transaction = CommonFixtures.transaction(status = TransactionStatus.PROCESSING)
        TestFakes.ongoingTransactionsRepository.add(transaction)

        useCase(transaction, responseMessage = "Done manually")

        assert(!TestFakes.ongoingTransactionsRepository.contains(transaction.id))
        assert(TestFakes.ongoingTransactionsRepository.snapshotQueued().none { it.id == transaction.id })
    }
}
