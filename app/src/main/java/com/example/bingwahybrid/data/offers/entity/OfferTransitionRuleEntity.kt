package com.example.bingwahybrid.data.offers.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.bingwahybrid.domain.enums.TransactionStatus
import java.util.UUID

@Entity(
    tableName = "offer_transition_rules",
    foreignKeys = [
        ForeignKey(
            entity = OfferEntity::class,
            parentColumns = ["id"],
            childColumns = ["sourceOfferId"],
            onDelete = ForeignKey.CASCADE
        ), ForeignKey(
            entity = OfferEntity::class,
            parentColumns = ["id"],
            childColumns = ["nextOfferId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(
            value = ["sourceOfferId", "transactionStatus", "nextOfferId"],
            unique = true,
        ),
        Index(value = ["nextOfferId"]),
    ]
)
data class OfferTransitionRuleEntity(
    @PrimaryKey val id: UUID,
    val sourceOfferId: UUID,
    val transactionStatus: TransactionStatus,
    val nextOfferId: UUID,
    val priority: Int = 0,
    @ColumnInfo(defaultValue = "0")
    val requireTopUp: Boolean = false,
    val topUpMessage: String? = null,
)