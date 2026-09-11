package com.onebingwa.app.transactions.infrastructure.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.onebingwa.app.offers.infrastructure.entity.OfferEntity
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
        ForeignKey(
            entity = OfferEntity::class,
            parentColumns = ["namespace", "id"],
            childColumns = ["offerNamespace", "offerId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["offerNamespace", "offerId"]),
        Index(value = ["transactionId", "offerId", "status"]),
    ],
)
data class TransactionHistoryEntity(
    @PrimaryKey val id: UUID,
    val transactionId: UUID,
    val offerNamespace: String? = null,
    val offerId: UUID? = null,
    val response: String,
    val status: TransactionStatus,
    val time: Long,
)
