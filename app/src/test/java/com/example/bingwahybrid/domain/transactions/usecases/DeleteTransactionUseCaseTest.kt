package com.example.bingwahybrid.domain.transactions.usecases

import com.example.bingwahybrid.domain.transactions.usecases.DeleteTransactionUseCase
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class DeleteTransactionUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: DeleteTransactionUseCase

    @Test
    fun `deletes transaction and relays deleted event`() = runTest {
        val transaction = CommonFixtures.transaction()
        TestFakes.ongoingTransactionsRepository.add(transaction)
        coEvery { TestFakes.transactionRepository.getTransactionById(transaction.id) } returns transaction
        coEvery { TestFakes.transactionRepository.deleteTransaction(transaction.id, true) } returns Unit

        useCase(transaction.id)

        coVerify(exactly = 1) { TestFakes.transactionRepository.deleteTransaction(transaction.id, true) }
        assert(!TestFakes.ongoingTransactionsRepository.contains(transaction.id))
        assert(TestFakes.ongoingTransactionsRepository.snapshotQueued().none { it.id == transaction.id })
    }

    @Test
    fun `throws when transaction does not exist`() = runTest {
        val transaction = CommonFixtures.transaction()
        coEvery { TestFakes.transactionRepository.getTransactionById(transaction.id) } returns null

        val result = runCatching { useCase(transaction.id) }

        assertTrue(result.isFailure)
    }
}
