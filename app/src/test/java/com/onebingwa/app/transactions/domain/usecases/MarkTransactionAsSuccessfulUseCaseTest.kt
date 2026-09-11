package com.onebingwa.app.transactions.domain.usecases

import com.onebingwa.app.transactions.domain.usecases.MarkTransactionAsSuccessfulUseCase
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import com.onebingwa.app.testutil.fixtures.CommonFixtures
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
