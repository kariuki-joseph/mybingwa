package com.example.bingwahybrid.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.bingwahybrid.data.offers.entity.OfferEntity
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import java.util.UUID

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"]
        ),
        ForeignKey(
            entity = OfferEntity::class,
            parentColumns = ["id"],
            childColumns = ["offerId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        androidx.room.Index(value = ["customerId"]),
        androidx.room.Index(value = ["customerId", "status", "time"]),
        androidx.room.Index(value = ["offerId"]),
        androidx.room.Index(value = ["mpesaCode"], unique = true),
        androidx.room.Index(value = ["parentTransactionId"]),
    ]
)
data class TransactionEntity(
    @PrimaryKey
    val id: UUID,
    val mpesaCode: String? = null,
    val customerId: Int,
    val offerId: UUID? = null,
    val recommendedSimForDialing: Int? = null,
    val amount: Int,
    val mpesaMessage: String,
    val time: Long,
    var responseMessage: String = "",
    var status: TransactionStatus = TransactionStatus.SCHEDULED,
    val type: TransactionType = TransactionType.TILL,
    val internalRetries: Int?,
    val externalRetries: Int?,
    val createdAt: Long = System.currentTimeMillis(),
    val deletedAt: Long? = null,
    @Embedded(prefix = "reschedule_") val rescheduleInfo: RescheduleInfoEntity?,
    val lastSynced: Long? = null,
    val parentTransactionId: UUID? = null,
)