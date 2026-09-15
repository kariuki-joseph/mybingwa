package com.onebingwa.app.transactions.domain.model

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionEqualityTest {

    @Test
    fun `transactions with same id but different status are not equal`() {
        val scheduled = CommonFixtures.transaction(status = TransactionStatus.SCHEDULED)
        val processing = scheduled.copy(status = TransactionStatus.PROCESSING)

        assertNotEquals(scheduled, processing)
        assertNotEquals(scheduled.hashCode(), processing.hashCode())
    }

    @Test
    fun `liveTransactions StateFlow emits when status changes for same id`() = runTest {
        val scheduled = CommonFixtures.transaction(status = TransactionStatus.SCHEDULED)
        val live = MutableStateFlow(mapOf(scheduled.id to scheduled))
        val statuses = mutableListOf<TransactionStatus>()

        val job = launch {
            live.collect { map ->
                map[scheduled.id]?.let { statuses.add(it.status) }
            }
        }
        advanceUntilIdle()

        live.value = mapOf(scheduled.id to scheduled.copy(status = TransactionStatus.PROCESSING))
        advanceUntilIdle()
        live.value = mapOf(scheduled.id to scheduled.copy(status = TransactionStatus.SUCCESS))
        advanceUntilIdle()
        job.cancel()

        assertEquals(
            listOf(
                TransactionStatus.SCHEDULED,
                TransactionStatus.PROCESSING,
                TransactionStatus.SUCCESS,
            ),
            statuses,
        )
    }
}
