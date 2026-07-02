package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import io.mockk.every
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.util.concurrent.PriorityBlockingQueue
import javax.inject.Inject

@HiltAndroidTest
class MarkTransactionAsSuccessfulUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: MarkTransactionAsSuccessfulUseCase

    private val ongoingTransactions = mutableSetOf<java.util.UUID>()
    private val transactionQueue = PriorityBlockingQueue<com.example.bingwahybrid.domain.model.Transaction>()

    @Before
    override fun setUpHilt() {
        super.setUpHilt()
        every { TestFakes.transactionRepository.ongoingTransactions } returns ongoingTransactions
        every { TestFakes.transactionRepository.transactionQueue } returns transactionQueue
    }

    @Test
    fun `no-ops when transaction is already successful`() = runTest {
        val transaction = CommonFixtures.transaction(status = TransactionStatus.SUCCESS)

        useCase(transaction)

        coVerify(exactly = 0) { TestFakes.transactionRepository.updateTransactionFields(any(), any(), any(), any(), any()) }
    }

    @Test
    fun `clears in-flight processing before marking success`() = runTest {
        val transaction = CommonFixtures.transaction(status = TransactionStatus.PROCESSING)
        ongoingTransactions.add(transaction.id)
        transactionQueue.add(transaction)

        useCase(transaction, responseMessage = "Done manually")

        assert(!ongoingTransactions.contains(transaction.id))
        assert(transactionQueue.none { it.id == transaction.id })
    }
}
