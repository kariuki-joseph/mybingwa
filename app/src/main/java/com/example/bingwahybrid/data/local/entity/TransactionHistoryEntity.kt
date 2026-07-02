package com.example.bingwahybrid.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.bingwahybrid.data.offers.entity.OfferEntity
import com.example.bingwahybrid.domain.enums.TransactionStatus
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
            parentColumns = ["id"],
            childColumns = ["offerId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["offerId"]),
        Index(value = ["transactionId", "offerId", "status"]),
    ],
)
data class TransactionHistoryEntity(
    @PrimaryKey val id: UUID,
    val transactionId: UUID,
    val offerId: UUID? = null,
    val response: String,
    val status: TransactionStatus,
    val time: Long,
)
