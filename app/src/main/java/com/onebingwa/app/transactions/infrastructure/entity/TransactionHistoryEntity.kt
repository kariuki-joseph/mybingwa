package com.onebingwa.app.transactions.infrastructure.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.onebingwa.app.domain.enums.TransactionStatus
import java.util.UUID

@Entity(
    tableName = "transaction_history",
    foreignKeys = [
        ForeignKey(
            entity = TransactionEntity::class,
            parentColumns = ["id"],
            childColumns = ["transactionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["transactionId"]),
        Index(value = ["transactionId", "status"]),
    ],
)
data class TransactionHistoryEntity(
    @PrimaryKey
    val id: UUID,
    val transactionId: UUID,
    val response: String,
    val status: TransactionStatus,
    val time: Long,
)