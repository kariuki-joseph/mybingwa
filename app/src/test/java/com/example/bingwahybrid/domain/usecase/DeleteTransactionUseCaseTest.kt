package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.PriorityBlockingQueue
import javax.inject.Inject

@HiltAndroidTest
class DeleteTransactionUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: DeleteTransactionUseCase

    private val transactionQueue = PriorityBlockingQueue<com.example.bingwahybrid.domain.model.Transaction>()

    @Before
    override fun setUpHilt() {
        super.setUpHilt()
        every { TestFakes.transactionRepository.transactionQueue } returns transactionQueue
    }

    @Test
    fun `deletes transaction and relays deleted event`() = runTest {
        val transaction = CommonFixtures.transaction()
        coEvery { TestFakes.transactionRepository.getTransactionById(transaction.id) } returns transaction
        coEvery { TestFakes.transactionRepository.deleteTransaction(transaction.id, true) } returns Unit

        useCase(transaction.id)

        coVerify(exactly = 1) { TestFakes.transactionRepository.deleteTransaction(transaction.id, true) }
    }

    @Test
    fun `throws when transaction does not exist`() = runTest {
        val transaction = CommonFixtures.transaction()
        coEvery { TestFakes.transactionRepository.getTransactionById(transaction.id) } returns null

        val result = runCatching { useCase(transaction.id) }

        assertTrue(result.isFailure)
    }
}
