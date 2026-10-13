package com.onebingwa.app.transactions.infrastructure.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import java.util.UUID

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["namespace", "offerId"]),
    ],
)
data class TransactionEntity(
    @PrimaryKey
    val id: UUID,
    val namespace: String,
    val offerId: UUID?,
    val type: TransactionType,
    val status: TransactionStatus,
    val responseMessage: String,
    val internalRetries: Int,
    val externalRetries: Int,
    val time: Long,
    val remoteTransactionId: UUID? = null,
    val commandId: String? = null,
)
