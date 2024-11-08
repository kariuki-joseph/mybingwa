package com.example.bingwahybrid.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.data.model.Transaction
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
    override val id: UUID,
    override val customerId: Int,
    override val offerId: UUID? = null,
    override val amount: Int,
    override val mpesaMessage: String,
    override val time: Long,
    override var responseMessage: String = "",
    @ColumnInfo(defaultValue = "SCHEDULED")
    override var status: TransactionStatus,
) : Transaction