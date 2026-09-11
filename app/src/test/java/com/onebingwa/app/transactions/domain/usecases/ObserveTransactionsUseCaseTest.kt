package com.onebingwa.app.transactions.domain.usecases

import com.onebingwa.app.transactions.domain.usecases.ObserveTransactionsUseCase
import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class ObserveTransactionsUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: ObserveTransactionsUseCase

    @Test
    fun `refreshes transactions and returns repository state flow`() = runTest {
        val flow = useCase()

        assertEquals(TestFakes.transactionRepository.transactions, flow)
        coVerify(exactly = 1) { TestFakes.transactionRepository.refreshTransactions() }
    }
}
