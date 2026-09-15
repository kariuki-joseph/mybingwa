package com.onebingwa.app.transactions.domain.model

import com.onebingwa.app.domain.enums.TransactionStatus
import java.util.UUID

class TransactionHistoryEntry private constructor(
    val id: UUID,
    val transactionId: UUID,
    val response: String,
    val status: TransactionStatus,
    val time: Long,
) {
    fun isSuccessful(): Boolean = status == TransactionStatus.SUCCESS

    fun copy(
        id: UUID = this.id,
        transactionId: UUID = this.transactionId,
        response: String = this.response,
        status: TransactionStatus = this.status,
        time: Long = this.time,
    ): TransactionHistoryEntry = reconstitute(
        id = id,
        transactionId = transactionId,
        response = response,
        status = status,
        time = time,
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TransactionHistoryEntry) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()

    companion object {
        fun create(
            id: UUID = UUID.randomUUID(),
            transactionId: UUID,
            response: String = "",
            status: TransactionStatus,
            time: Long = System.currentTimeMillis(),
        ): TransactionHistoryEntry = TransactionHistoryEntry(
            id = id,
            transactionId = transactionId,
            response = response.trim(),
            status = status,
            time = time,
        )

        fun reconstitute(
            id: UUID,
            transactionId: UUID,
            response: String,
            status: TransactionStatus,
            time: Long,
        ): TransactionHistoryEntry = TransactionHistoryEntry(
            id = id,
            transactionId = transactionId,
            response = response,
            status = status,
            time = time,
        )
    }
}