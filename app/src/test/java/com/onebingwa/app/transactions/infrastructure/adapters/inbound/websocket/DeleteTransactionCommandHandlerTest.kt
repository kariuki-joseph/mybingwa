package com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket

import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandId
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.transactions.application.ports.outbound.ActiveJobLeasePort
import com.onebingwa.app.transactions.domain.model.JobLease
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.domain.usecases.DeleteTransactionUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class DeleteTransactionCommandHandlerTest {

    private val activeJobLease = mockk<ActiveJobLeasePort>(relaxed = true)
    private val transactionRepository = mockk<TransactionRepository>(relaxed = true)
    private val deleteTransactionUseCase = mockk<DeleteTransactionUseCase>(relaxed = true)
    private val handler = DeleteTransactionCommandHandler(
        activeJobLease,
        transactionRepository,
        deleteTransactionUseCase,
    )

    @Test
    fun `handles transaction delete command`() = runTest {
        val context = context()

        assertTrue(handler.canHandle(context))
        assertFalse(handler.canHandle(context.copy(command = CommandName.reconstitute("transaction.retry"))))
        assertFalse(handler.canHandle(context.copy(command = CommandName.reconstitute("transaction.run"))))
        assertFalse(handler.canHandle(context.copy(command = CommandName.reconstitute("process_transaction"))))
    }

    @Test
    fun `deletes local transaction bound to command lease`() = runTest {
        val commandId = "dddddddd-dddd-4ddd-8ddd-dddddddddddd"
        val localId = UUID.fromString("bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb")
        val local = localTransaction(id = localId, namespace = "cluster-1")
        every { activeJobLease.active } returns JobLease.create(
            commandId = commandId,
            fencingToken = 1,
            leaseTtlSeconds = 40,
            localTransactionId = localId,
        )
        coEvery { transactionRepository.getTransactionById(localId) } returns local

        handler.handle(
            context(
                clusterId = "cluster-1",
                commandId = CommandId.reconstitute(commandId),
            ),
        )

        coVerify(exactly = 1) { deleteTransactionUseCase(local.id) }
    }

    @Test
    fun `ignores when no local row is bound to lease`() = runTest {
        val commandId = "dddddddd-dddd-4ddd-8ddd-dddddddddddd"
        every { activeJobLease.active } returns JobLease.create(
            commandId = commandId,
            fencingToken = 1,
            leaseTtlSeconds = 40,
        )

        handler.handle(
            context(
                clusterId = "cluster-1",
                commandId = CommandId.reconstitute(commandId),
            ),
        )

        coVerify(exactly = 0) { deleteTransactionUseCase(any()) }
    }

    @Test
    fun `does not delete when cluster partition is missing`() = runTest {
        handler.handle(
            context(
                clusterId = null,
                commandId = CommandId.reconstitute("dddddddd-dddd-4ddd-8ddd-dddddddddddd"),
            ),
        )

        coVerify(exactly = 0) { deleteTransactionUseCase(any()) }
    }

    @Test
    fun `does not delete when namespace mismatches`() = runTest {
        val commandId = "dddddddd-dddd-4ddd-8ddd-dddddddddddd"
        val localId = UUID.fromString("bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb")
        val local = localTransaction(id = localId, namespace = "other-cluster")
        every { activeJobLease.active } returns JobLease.create(
            commandId = commandId,
            fencingToken = 1,
            leaseTtlSeconds = 40,
            localTransactionId = localId,
        )
        coEvery { transactionRepository.getTransactionById(localId) } returns local

        handler.handle(
            context(
                clusterId = "cluster-1",
                commandId = CommandId.reconstitute(commandId),
            ),
        )

        coVerify(exactly = 0) { deleteTransactionUseCase(any()) }
    }

    private fun localTransaction(
        id: UUID = UUID.randomUUID(),
        namespace: String = "cluster-1",
    ): Transaction = Transaction.reconstitute(
        id = id,
        namespace = namespace,
        offerId = null,
        type = TransactionType.TILL,
        status = TransactionStatus.SCHEDULED,
        offer = null,
        time = System.currentTimeMillis(),
    )

    private fun context(
        command: String = "transaction.delete",
        clusterId: String? = "cluster-1",
        commandId: CommandId? = null,
    ): CommandContext {
        val payload = buildMap<String, Any?> {
            if (clusterId != null) put("cluster_id", clusterId)
        }
        return CommandContext(
            command = CommandName.reconstitute(command),
            payload = payload,
            id = commandId,
        )
    }
}
