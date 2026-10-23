package com.onebingwa.app.transactions.infrastructure.repository

import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import java.util.Collections
import java.util.UUID
import java.util.concurrent.PriorityBlockingQueue
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OngoingTransactionsRepositoryImpl @Inject constructor() : OngoingTransactionsRepository {
    private val dialQueue = PriorityBlockingQueue<Transaction>()
    private val ongoingIds = Collections.synchronizedSet(mutableSetOf<UUID>())
    private val queuedIds = Collections.synchronizedSet(mutableSetOf<UUID>())
    private val ongoingNamespaces = Collections.synchronizedMap(mutableMapOf<UUID, String>())
    private val dialLock = Any()

    override fun all(): Set<UUID> = synchronized(dialLock) { ongoingIds.toSet() }

    override fun contains(transactionId: UUID): Boolean =
        synchronized(dialLock) { transactionId in ongoingIds }

    override fun add(transaction: Transaction): Boolean = synchronized(dialLock) {
        if (!ongoingIds.add(transaction.id)) {
            return false
        }
        ongoingNamespaces[transaction.id] = transaction.namespace
        queuedIds.add(transaction.id)
        dialQueue.add(transaction)
        true
    }

    override fun requeue(transaction: Transaction): Boolean = synchronized(dialLock) {
        if (!queuedIds.add(transaction.id)) {
            return false
        }
        ongoingIds.add(transaction.id)
        ongoingNamespaces[transaction.id] = transaction.namespace
        dialQueue.add(transaction)
        true
    }

    override fun remove(transactionId: UUID) {
        synchronized(dialLock) {
            ongoingIds.remove(transactionId)
            ongoingNamespaces.remove(transactionId)
            if (queuedIds.remove(transactionId)) {
                dialQueue.removeIf { it.id == transactionId }
            }
        }
    }

    override fun clear() {
        synchronized(dialLock) {
            ongoingIds.clear()
            ongoingNamespaces.clear()
            queuedIds.clear()
            dialQueue.clear()
        }
    }

    override fun snapshotQueued(): List<Transaction> = synchronized(dialLock) {
        dialQueue.toList()
    }

    override fun inFlightNamespaces(): Set<String> = synchronized(dialLock) {
        ongoingNamespaces.values.toSet()
    }

    override fun peekNext(): Transaction? = dialQueue.peek()

    override fun pollNext(): Transaction? = synchronized(dialLock) {
        val transaction = dialQueue.poll() ?: return null
        queuedIds.remove(transaction.id)
        transaction
    }
}
