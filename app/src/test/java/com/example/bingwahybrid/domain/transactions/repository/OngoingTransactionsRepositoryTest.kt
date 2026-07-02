package com.example.bingwahybrid.domain.transactions.repository

import com.example.bingwahybrid.data.transactions.repository.OngoingTransactionsRepositoryImpl
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.testutil.fixtures.CommonFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class OngoingTransactionsRepositoryTest {

    private lateinit var repository: OngoingTransactionsRepositoryImpl

    @Before
    fun setUp() {
        repository = OngoingTransactionsRepositoryImpl()
    }

    @Test
    fun `add enqueues transaction once`() {
        val transaction = scheduledTransaction()

        assertTrue(repository.add(transaction))
        assertEquals(1, repository.snapshotQueued().size)
        assertEquals(transaction.id, repository.peekNext()?.id)
        assertTrue(repository.contains(transaction.id))
    }

    @Test
    fun `duplicate add for same id is rejected and queue stays single entry`() {
        val transaction = scheduledTransaction()
        val duplicate = transaction.copy(responseMessage = "different payload")

        assertTrue(repository.add(transaction))
        assertFalse(repository.add(duplicate))
        assertEquals(1, repository.snapshotQueued().size)
        assertEquals(transaction.responseMessage, repository.peekNext()?.responseMessage)
    }

    @Test
    fun `duplicate add is rejected while transaction is being processed after poll`() {
        val transaction = scheduledTransaction()

        assertTrue(repository.add(transaction))
        assertNotNull(repository.pollNext())

        assertTrue(repository.contains(transaction.id))
        assertFalse(repository.add(transaction.copy(status = TransactionStatus.SCHEDULED)))
        assertTrue(repository.snapshotQueued().isEmpty())
    }

    @Test
    fun `different transaction ids can be queued concurrently`() {
        val first = scheduledTransaction()
        val second = scheduledTransaction()

        assertTrue(repository.add(first))
        assertTrue(repository.add(second))

        assertEquals(2, repository.snapshotQueued().size)
        assertEquals(setOf(first.id, second.id), repository.all())
    }

    @Test
    fun `poll keeps transaction ongoing until removed`() {
        val transaction = scheduledTransaction()
        repository.add(transaction)

        val polled = repository.pollNext()

        assertEquals(transaction.id, polled?.id)
        assertTrue(repository.contains(transaction.id))
        assertTrue(repository.snapshotQueued().isEmpty())
    }

    @Test
    fun `requeue succeeds after poll and rejects duplicate queue entry`() {
        val transaction = scheduledTransaction()
        repository.add(transaction)
        repository.pollNext()

        val retried = transaction.copy(
            internalRetries = 1,
            status = TransactionStatus.SCHEDULED,
        )

        assertTrue(repository.requeue(retried))
        assertFalse(repository.requeue(retried))
        assertEquals(1, repository.snapshotQueued().size)
        assertEquals(retried.internalRetries, repository.peekNext()?.internalRetries)
    }

    @Test
    fun `requeue is rejected when transaction is already queued`() {
        val transaction = scheduledTransaction()

        assertTrue(repository.add(transaction))
        assertFalse(repository.requeue(transaction.copy(internalRetries = 1)))
        assertEquals(1, repository.snapshotQueued().size)
    }

    @Test
    fun `remove clears queued transaction`() {
        val transaction = scheduledTransaction()
        repository.add(transaction)

        repository.remove(transaction.id)

        assertFalse(repository.contains(transaction.id))
        assertTrue(repository.snapshotQueued().isEmpty())
        assertNull(repository.peekNext())
    }

    @Test
    fun `remove clears ongoing transaction that is being processed`() {
        val transaction = scheduledTransaction()
        repository.add(transaction)
        repository.pollNext()

        repository.remove(transaction.id)

        assertFalse(repository.contains(transaction.id))
        assertTrue(repository.snapshotQueued().isEmpty())
    }

    @Test
    fun `clear resets ongoing and queued state`() {
        val first = scheduledTransaction()
        val second = scheduledTransaction()
        repository.add(first)
        repository.add(second)
        repository.pollNext()

        repository.clear()

        assertTrue(repository.all().isEmpty())
        assertTrue(repository.snapshotQueued().isEmpty())
        assertNull(repository.peekNext())
    }

    private fun scheduledTransaction() =
        CommonFixtures.transaction(status = TransactionStatus.SCHEDULED)
}
