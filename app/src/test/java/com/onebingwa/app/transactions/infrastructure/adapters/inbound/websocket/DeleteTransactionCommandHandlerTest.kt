package com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket

import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandId
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.domain.usecases.DeleteTransactionUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class DeleteTransactionCommandHandlerTest {

    private val transactionRepository = mockk<TransactionRepository>(relaxed = true)
    private val deleteTransactionUseCase = mockk<DeleteTransactionUseCase>(relaxed = true)
    private val handler = DeleteTransactionCommandHandler(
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
    fun `deletes local transaction matching remote transaction_id`() = runTest {
        val remoteId = UUID.fromString("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa")
        val local = localTransaction(
            id = UUID.fromString("bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb"),
            namespace = "cluster-1",
            remoteTransactionId = remoteId,
            commandId = "dddddddd-dddd-4ddd-8ddd-dddddddddddd",
        )
        coEvery { transactionRepository.findByRemoteTransactionId(remoteId) } returns local

        handler.handle(
            context(
                transactionId = remoteId.toString(),
                clusterId = "cluster-1",
                commandId = CommandId.reconstitute("eeeeeeee-eeee-4eee-8eee-eeeeeeeeeeee"),
            ),
        )

        coVerify(exactly = 1) { deleteTransactionUseCase(local.id) }
    }

    @Test
    fun `ignores when no local row matches`() = runTest {
        val remoteId = UUID.fromString("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa")
        coEvery { transactionRepository.findByRemoteTransactionId(remoteId) } returns null

        handler.handle(context(transactionId = remoteId.toString(), clusterId = "cluster-1"))

        coVerify(exactly = 0) { deleteTransactionUseCase(any()) }
    }

    @Test
    fun `does not delete when cluster partition is missing`() = runTest {
        handler.handle(
            context(
                transactionId = "aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa",
                clusterId = null,
            ),
        )

        coVerify(exactly = 0) { transactionRepository.findByRemoteTransactionId(any()) }
        coVerify(exactly = 0) { deleteTransactionUseCase(any()) }
    }

    @Test
    fun `does not delete when namespace mismatches`() = runTest {
        val remoteId = UUID.fromString("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa")
        val local = localTransaction(
            namespace = "other-cluster",
            remoteTransactionId = remoteId,
        )
        coEvery { transactionRepository.findByRemoteTransactionId(remoteId) } returns local

        handler.handle(context(transactionId = remoteId.toString(), clusterId = "cluster-1"))

        coVerify(exactly = 0) { deleteTransactionUseCase(any()) }
    }

    private fun localTransaction(
        id: UUID = UUID.randomUUID(),
        namespace: String = "cluster-1",
        remoteTransactionId: UUID? = null,
        commandId: String? = null,
    ): Transaction = Transaction.reconstitute(
        id = id,
        namespace = namespace,
        offerId = null,
        type = TransactionType.TILL,
        status = TransactionStatus.SCHEDULED,
        offer = null,
        time = System.currentTimeMillis(),
        remoteTransactionId = remoteTransactionId,
        commandId = commandId,
    )

    private fun context(
        command: String = "transaction.delete",
        transactionId: String? = "aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa",
        clusterId: String? = "cluster-1",
        commandId: CommandId? = null,
    ): CommandContext {
        val payload = buildMap<String, Any?> {
            if (transactionId != null) put("transaction_id", transactionId)
            if (clusterId != null) put("cluster_id", clusterId)
        }
        return CommandContext(
            command = CommandName.reconstitute(command),
            payload = payload,
            id = commandId,
        )
    }
}
