package com.onebingwa.app.offers.infrastructure.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.onebingwa.app.domain.enums.TransactionStatus
import java.util.UUID

@Entity(
    tableName = "offer_transition_rules",
    foreignKeys = [
        ForeignKey(
            entity = OfferEntity::class,
            parentColumns = ["namespace", "id"],
            childColumns = ["namespace", "sourceOfferId"],
            onDelete = ForeignKey.CASCADE
        ), ForeignKey(
            entity = OfferEntity::class,
            parentColumns = ["namespace", "id"],
            childColumns = ["namespace", "nextOfferId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(
            value = ["namespace", "sourceOfferId", "transactionStatus", "nextOfferId"],
            unique = true,
        ),
        Index(value = ["namespace", "nextOfferId"]),
    ]
)
data class OfferTransitionRuleEntity(
    @PrimaryKey val id: UUID,
    @ColumnInfo(defaultValue = "''")
    val namespace: String = "",
    val sourceOfferId: UUID,
    val transactionStatus: TransactionStatus,
    val nextOfferId: UUID,
    val priority: Int = 0,
    @ColumnInfo(defaultValue = "0")
    val requireTopUp: Boolean = false,
    val topUpMessage: String? = null,
)
