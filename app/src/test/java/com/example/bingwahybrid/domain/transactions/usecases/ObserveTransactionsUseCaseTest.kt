package com.example.bingwahybrid.domain.transactions.usecases

import com.example.bingwahybrid.domain.transactions.usecases.ObserveTransactionsUseCase
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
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
