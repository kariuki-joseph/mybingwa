package com.onebingwa.app.testutil.transactions

import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import java.util.UUID
import java.util.concurrent.PriorityBlockingQueue

class FakeOngoingTransactionsRepository(
    private val ids: MutableSet<UUID>,
) : OngoingTransactionsRepository {
    val queue = PriorityBlockingQueue<Transaction>()
    private val queuedIds = mutableSetOf<UUID>()
    private val namespaces = mutableMapOf<UUID, String>()

    override fun all(): Set<UUID> = ids.toSet()

    override fun contains(transactionId: UUID): Boolean = transactionId in ids

    override fun add(transaction: Transaction): Boolean {
        if (!ids.add(transaction.id)) {
            return false
        }
        namespaces[transaction.id] = transaction.namespace
        queuedIds.add(transaction.id)
        queue.add(transaction)
        return true
    }

    override fun requeue(transaction: Transaction): Boolean {
        if (!queuedIds.add(transaction.id)) {
            return false
        }
        ids.add(transaction.id)
        namespaces[transaction.id] = transaction.namespace
        queue.add(transaction)
        return true
    }

    override fun remove(transactionId: UUID) {
        ids.remove(transactionId)
        namespaces.remove(transactionId)
        if (queuedIds.remove(transactionId)) {
            queue.removeIf { it.id == transactionId }
        }
    }

    override fun clear() {
        ids.clear()
        namespaces.clear()
        queuedIds.clear()
        queue.clear()
    }

    override fun snapshotQueued(): List<Transaction> = queue.toList()

    override fun inFlightNamespaces(): Set<String> = namespaces.values.toSet()

    override fun peekNext(): Transaction? = queue.peek()

    override fun pollNext(): Transaction? {
        val transaction = queue.poll() ?: return null
        queuedIds.remove(transaction.id)
        return transaction
    }
}

fun ongoingTransactionsTestSet(): MutableSet<UUID> = mutableSetOf()

fun OngoingTransactionsRepository.asFake(ids: MutableSet<UUID>): FakeOngoingTransactionsRepository =
    this as FakeOngoingTransactionsRepository
