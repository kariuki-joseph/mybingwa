package com.example.bingwahybrid.domain.transactions.usecases

import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.every
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.UUID
import javax.inject.Inject

@HiltAndroidTest
class ObserveTransactionStatusUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: ObserveTransactionStatusUseCase

    @Test
    fun `emits success result when transaction reaches terminal success`() = runTest {
        val transaction = CommonFixtures.transaction(status = TransactionStatus.PROCESSING)
        val liveTransactions = MutableStateFlow(mapOf(transaction.id to transaction))
        every { TestFakes.transactionRepository.liveTransactions } returns liveTransactions

        val results = mutableListOf<Pair<Boolean, String>>()
        val job = launch {
            useCase(transaction.id).collect { results.add(it) }
        }
        advanceUntilIdle()

        liveTransactions.value = mapOf(
            transaction.id to transaction.copy(
                status = TransactionStatus.SUCCESS,
                responseMessage = "Completed",
            ),
        )
        advanceUntilIdle()
        job.cancel()

        assertEquals(1, results.size)
        assertEquals(true, results.first().first)
        assertEquals("Completed", results.first().second)
    }

    @Test
    fun `emits when transaction reaches terminal success after early retry scheduling`() = runTest {
        val transaction = CommonFixtures.transaction(status = TransactionStatus.FAILED)
        val liveTransactions = MutableStateFlow<Map<UUID, Transaction>>(emptyMap())
        every { TestFakes.transactionRepository.liveTransactions } returns liveTransactions

        val results = mutableListOf<Pair<Boolean, String>>()
        val job = launch {
            useCase(transaction.id).collect { results.add(it) }
        }
        advanceUntilIdle()

        liveTransactions.value = mapOf(
            transaction.id to transaction.copy(status = TransactionStatus.SCHEDULED),
        )
        advanceUntilIdle()
        liveTransactions.value = mapOf(
            transaction.id to transaction.copy(
                status = TransactionStatus.SUCCESS,
                responseMessage = "Failed. Cannot re-run a previously completed transaction",
            ),
        )
        advanceUntilIdle()
        job.cancel()

        assertEquals(1, results.size)
        assertEquals(true, results.first().first)
        assertEquals(
            "Failed. Cannot re-run a previously completed transaction",
            results.first().second,
        )
    }
}
