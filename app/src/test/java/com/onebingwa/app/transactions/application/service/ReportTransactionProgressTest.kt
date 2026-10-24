package com.onebingwa.app.transactions.application.service

import com.google.gson.Gson
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.outbox.application.ports.outbound.OutboxPort
import com.onebingwa.app.outbox.domain.OutboxEventType
import com.onebingwa.app.outbox.infrastructure.entity.OutboxEventEntity
import com.onebingwa.app.transactions.application.ports.outbound.ActiveJobLeasePort
import com.onebingwa.app.transactions.domain.model.JobLease
import com.onebingwa.app.transactions.domain.model.Transaction
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class ReportTransactionProgressTest {

    private val commandId = "dddddddd-dddd-4ddd-8ddd-dddddddddddd"
    private val clusterId = "bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb"

    @Test
    fun `maps local statuses to API statuses`() {
        assertEquals("scheduled", ReportTransactionProgress.mapStatus(TransactionStatus.SCHEDULED)?.apiStatus)
        assertEquals("running", ReportTransactionProgress.mapStatus(TransactionStatus.PROCESSING)?.apiStatus)
        assertEquals("succeeded", ReportTransactionProgress.mapStatus(TransactionStatus.SUCCESS)?.apiStatus)
        assertEquals("failed", ReportTransactionProgress.mapStatus(TransactionStatus.FAILED)?.apiStatus)
        assertNull(ReportTransactionProgress.mapStatus(TransactionStatus.UNMATCHED))
    }

    @Test
    fun `skips report when lease is unbound`() = runTest {
        val outbox = RecordingOutbox()
        val reporter = ReportTransactionProgress(outbox, Gson(), FakeLease())
        val local = Transaction.create(namespace = "local-only", type = TransactionType.TILL)

        reporter.reportStatus(local.copy(status = TransactionStatus.PROCESSING))

        assertEquals(0, outbox.appends.size)
    }

    @Test
    fun `refuses append without matching active lease`() = runTest {
        val outbox = RecordingOutbox()
        val reporter = ReportTransactionProgress(outbox, Gson(), FakeLease())
        val txn = Transaction.create(namespace = clusterId)

        reporter.reportStatus(txn.copy(status = TransactionStatus.PROCESSING))
        reporter.reportUssdScreen(txn, "Enter amount")

        assertEquals(0, outbox.appends.size)
    }

    @Test
    fun `enqueues result by commandId never payment txn id`() = runTest {
        val outbox = RecordingOutbox()
        val local = Transaction.create(namespace = clusterId, type = TransactionType.TILL)
        val lease = FakeLease().withBound(commandId, fencingToken = 3, local.id)
        val reporter = ReportTransactionProgress(outbox, Gson(), lease)

        reporter.reportStatus(local.copy(status = TransactionStatus.PROCESSING))

        assertEquals(1, outbox.appends.size)
        val call = outbox.appends.single()
        assertEquals(commandId, call.commandId)
        assertEquals(3L, call.fencingToken)
        assertEquals(OutboxEventType.RESULT, call.eventType)
    }

    @Test
    fun `failed final result enqueues response message`() = runTest {
        val outbox = RecordingOutbox()
        val txn = Transaction.create(namespace = clusterId, type = TransactionType.TILL)
        val lease = FakeLease().withBound(commandId, fencingToken = 5, txn.id)
        val reporter = ReportTransactionProgress(outbox, Gson(), lease)
        val failureText = "Sorry, you have insufficient airtime."

        reporter.reportStatus(
            txn.copy(
                status = TransactionStatus.FAILED,
                responseMessage = failureText,
            ),
        )

        assertEquals(1, outbox.appends.size)
        val call = outbox.appends.single()
        assertEquals(OutboxEventType.RESULT, call.eventType)
        assertTrue(call.payloadJson.contains(failureText))
        assertTrue(call.payloadJson.contains("\"status\":\"failed\""))
    }

    @Test
    fun `ussd screen enqueues with fencing token`() = runTest {
        val outbox = RecordingOutbox()
        val txn = Transaction.create(namespace = clusterId)
        val lease = FakeLease().withBound(commandId, fencingToken = 7, txn.id)
        val reporter = ReportTransactionProgress(outbox, Gson(), lease)

        assertTrue(reporter.reportUssdScreen(txn, "Enter amount"))

        assertEquals(1, outbox.appends.size)
        assertEquals(OutboxEventType.USSD_SCREEN, outbox.appends.single().eventType)
        assertEquals(7L, outbox.appends.single().fencingToken)
    }

    @Test
    fun `flush returns false when rejected rows remain`() = runTest {
        val outbox = RecordingOutbox().also {
            it.rejected += OutboxEventEntity(
                id = 1,
                commandId = commandId,
                fencingToken = 1,
                sequence = 1,
                eventType = OutboxEventType.USSD_SCREEN,
                payload = "{}",
            )
        }
        val reporter = ReportTransactionProgress(
            outbox,
            Gson(),
            FakeLease().withBound(commandId, 1, UUID.randomUUID()),
        )
        assertFalse(reporter.flush(commandId, timeoutMs = 100))
    }

    private class FakeLease : ActiveJobLeasePort {
        override var active: JobLease? = null
            private set

        override fun currentNodeAttempts(): Int = if (active == null) 0 else 1

        override fun replaceActive(lease: JobLease?) {
            active = lease
        }

        override fun bindLocalTransaction(transactionId: UUID) {
            active = active?.bind(transactionId)
        }

        override fun leaseFor(transactionId: UUID): JobLease? =
            active?.takeIf { it.localTransactionId == transactionId }

        override suspend fun renewActive() = Unit

        override suspend fun renewForCheckout(waitBudgetMs: Long) = Unit
        override fun remainingLeaseMs(): Long = 60_000L

        override fun clearActive() {
            active = null
        }

        fun withBound(commandId: String, fencingToken: Long, localTransactionId: UUID): FakeLease {
            replaceActive(
                JobLease.create(
                    commandId = commandId,
                    fencingToken = fencingToken,
                    leaseTtlSeconds = 40,
                    localTransactionId = localTransactionId,
                ),
            )
            return this
        }
    }

    private class RecordingOutbox : OutboxPort {
        data class Append(
            val commandId: String,
            val fencingToken: Long,
            val eventType: OutboxEventType,
            val payloadJson: String,
        )

        val appends = mutableListOf<Append>()
        val rejected = mutableListOf<OutboxEventEntity>()
        var pending = 0

        override suspend fun append(
            commandId: String,
            fencingToken: Long,
            eventType: OutboxEventType,
            payloadJson: String,
        ): OutboxEventEntity {
            appends += Append(commandId, fencingToken, eventType, payloadJson)
            pending++
            return OutboxEventEntity(
                id = appends.size.toLong(),
                commandId = commandId,
                fencingToken = fencingToken,
                sequence = appends.size.toLong(),
                eventType = eventType,
                payload = payloadJson,
            )
        }

        override suspend fun pendingCount(commandId: String): Int = pending

        override suspend fun pendingBatch(commandId: String, limit: Int) = emptyList<OutboxEventEntity>()

        override suspend fun markSent(id: Long): Int = 0

        override suspend fun recordFailure(id: Long, error: String?): Int = 0

        override suspend fun rejectAllPending(commandId: String, error: String?): Int = 0

        override suspend fun rejectedFor(commandId: String) = rejected.filter { it.commandId == commandId }

        override suspend fun commandsWithPending() = emptyList<String>()

        override suspend fun pruneSent(before: Long): Int = 0

        override fun wakeRelay() = Unit
    }
}
