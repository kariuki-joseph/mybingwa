package com.example.bingwahybrid.domain.transactions.repository

import com.example.bingwahybrid.domain.model.Transaction
import java.util.UUID

interface OngoingTransactionsRepository {
    fun all(): Set<UUID>

    fun contains(transactionId: UUID): Boolean

    fun add(transaction: Transaction): Boolean

    fun requeue(transaction: Transaction): Boolean

    fun remove(transactionId: UUID)

    fun clear()

    fun snapshotQueued(): List<Transaction>

    fun peekNext(): Transaction?

    fun pollNext(): Transaction?
}
