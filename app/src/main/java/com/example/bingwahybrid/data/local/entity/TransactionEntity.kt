package com.example.bingwahybrid.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.bingwahybrid.data.enums.TransactionStatus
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
        androidx.room.Index(value = ["offerId"])
    ]
)
data class TransactionEntity(
    @PrimaryKey
    val id: UUID,
    val customerId: Int,
    val offerId: UUID? = null,
    val amount: Int,
    val mpesaMessage: String,
    val time: Long,
    var responseMessage: String = "",
    @ColumnInfo(defaultValue = "SCHEDULED")
    var status: TransactionStatus,
    var parentTransactionId: UUID? = null,
    var isRescheduled: Boolean = false,
)