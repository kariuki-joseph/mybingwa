package com.onebingwa.app.transactions.application.ports.outbound

import com.onebingwa.app.transactions.domain.model.JobLease
import java.util.UUID

interface ActiveJobLeasePort {
    val active: JobLease?

    fun currentNodeAttempts(): Int

    fun replaceActive(lease: JobLease?)

    fun bindLocalTransaction(transactionId: UUID)

    fun leaseFor(transactionId: UUID): JobLease?

    fun holds(transactionId: UUID): Boolean = leaseFor(transactionId) != null

    suspend fun renewActive()

    suspend fun renewForCheckout(waitBudgetMs: Long)

    fun remainingLeaseMs(): Long

    fun clearActive()
}
