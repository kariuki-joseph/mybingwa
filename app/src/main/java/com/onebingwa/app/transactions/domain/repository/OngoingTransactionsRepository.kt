package com.onebingwa.app.transactions.domain.repository

import com.onebingwa.app.transactions.domain.model.Transaction
import java.util.UUID

interface OngoingTransactionsRepository {
    fun all(): Set<UUID>

    fun contains(transactionId: UUID): Boolean

    fun add(transaction: Transaction): Boolean

    fun requeue(transaction: Transaction): Boolean

    fun remove(transactionId: UUID)

    fun clear()

    fun snapshotQueued(): List<Transaction>

    /** Cluster namespaces with at least one in-flight (queued or dialing) transaction. */
    fun inFlightNamespaces(): Set<String>

    fun peekNext(): Transaction?

    fun pollNext(): Transaction?
}
