package com.onebingwa.app.domain.transactions.usecases

import com.onebingwa.app.domain.transactions.usecases.DialPausedTransactionsUseCase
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
