package com.onebingwa.app.transactions.domain.model

import java.util.UUID

data class JobLease(
    val commandId: String,
    val fencingToken: Long,
    val leaseTtlSeconds: Int,
    val localTransactionId: UUID? = null,
) {
    init {
        require(commandId.isNotBlank()) { "JobLease commandId cannot be blank" }
        require(fencingToken > 0) { "JobLease fencingToken must be positive" }
        require(leaseTtlSeconds > 0) { "JobLease leaseTtlSeconds must be positive" }
    }

    fun bind(localTransactionId: UUID): JobLease =
        copy(localTransactionId = localTransactionId)

    fun withTtl(leaseTtlSeconds: Int): JobLease =
        copy(leaseTtlSeconds = leaseTtlSeconds.coerceAtLeast(1))

    companion object {
        fun create(
            commandId: String,
            fencingToken: Long,
            leaseTtlSeconds: Int,
            localTransactionId: UUID? = null,
        ): JobLease = JobLease(
            commandId = commandId.trim(),
            fencingToken = fencingToken,
            leaseTtlSeconds = leaseTtlSeconds.coerceAtLeast(1),
            localTransactionId = localTransactionId,
        )
    }
}
