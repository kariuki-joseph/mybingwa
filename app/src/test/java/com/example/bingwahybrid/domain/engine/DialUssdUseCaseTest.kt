package com.example.bingwahybrid.domain.engine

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
class DialUssdUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: DialUssdUseCase

    private val ongoingTransactions = mutableSetOf<java.util.UUID>()
    private val transactionQueue = PriorityBlockingQueue<com.example.bingwahybrid.domain.model.Transaction>()

    @Before
    override fun setUpHilt() {
        super.setUpHilt()
        every { TestFakes.transactionRepository.ongoingTransactions } returns ongoingTransactions
        every { TestFakes.transactionRepository.transactionQueue } returns transactionQueue
    }

    @Test
    fun `skips dialing when transaction already succeeded`() = runTest {
        val transaction = CommonFixtures.transaction(status = TransactionStatus.SUCCESS)

        useCase(transaction)

        coVerify(exactly = 0) { TestFakes.transactionRepository.addLiveTransaction(any()) }
    }
}
