package com.onebingwa.app.transactions.domain.usecases

import com.onebingwa.app.transactions.domain.usecases.DialSkippedTransactionsUseCase
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class DialSkippedTransactionsUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: DialSkippedTransactionsUseCase

    @Test
    fun `queries scheduled transactions within lookback window`() = runTest {
        val scheduled = CommonFixtures.transaction(status = TransactionStatus.SCHEDULED)
        coEvery { TestFakes.transactionRepository.getTransactionsByStatusWithinDays(TransactionStatus.PROCESSING, 2) } returns emptyList()
        coEvery { TestFakes.transactionRepository.getTransactionsByStatusWithinDays(TransactionStatus.RESCHEDULED, 2) } returns emptyList()
        coEvery { TestFakes.transactionRepository.getTransactionsByStatusWithinDays(TransactionStatus.SCHEDULED, 2) } returns listOf(scheduled)

        useCase()

        coVerify(exactly = 1) {
            TestFakes.transactionRepository.getTransactionsByStatusWithinDays(TransactionStatus.SCHEDULED, 2)
        }
    }

    @Test
    fun `skips scheduled transactions already ongoing`() = runTest {
        val scheduled = CommonFixtures.transaction(status = TransactionStatus.SCHEDULED)
        TestFakes.ongoingTransactionsRepository.add(scheduled)
        coEvery { TestFakes.transactionRepository.getTransactionsByStatusWithinDays(TransactionStatus.PROCESSING, 2) } returns emptyList()
        coEvery { TestFakes.transactionRepository.getTransactionsByStatusWithinDays(TransactionStatus.RESCHEDULED, 2) } returns emptyList()
        coEvery { TestFakes.transactionRepository.getTransactionsByStatusWithinDays(TransactionStatus.SCHEDULED, 2) } returns listOf(scheduled)

        useCase()

        coVerify(exactly = 0) { TestFakes.transactionRepository.addLiveTransaction(scheduled) }
    }
}
