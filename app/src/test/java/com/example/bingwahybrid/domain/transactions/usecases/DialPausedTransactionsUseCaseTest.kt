package com.example.bingwahybrid.domain.transactions.usecases

import com.example.bingwahybrid.domain.transactions.usecases.DialPausedTransactionsUseCase
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class DialPausedTransactionsUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: DialPausedTransactionsUseCase

    @Test
    fun `loads paused transactions before dialing`() = runTest {
        coEvery { TestFakes.transactionRepository.getTransactionsByStatus(TransactionStatus.PAUSED) } returns emptyList()

        useCase()

        coVerify(exactly = 1) { TestFakes.transactionRepository.getTransactionsByStatus(TransactionStatus.PAUSED) }
    }
}
