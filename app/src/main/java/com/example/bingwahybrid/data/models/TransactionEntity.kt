package com.example.bingwahybrid.data.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.bingwahybrid.data.enums.TransactionStatus

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(entity = CustomerEntity::class, parentColumns = ["id"], childColumns = ["customerId"]),
        ForeignKey(entity = OfferEntity::class, parentColumns = ["id"], childColumns = ["offerId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [
        androidx.room.Index(value = ["customerId"]),
        androidx.room.Index(value = ["offerId"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    override val id: Int = 0,
    override val customerId: Int,
    override val offerId: Int? = null,
    override val amount : Int,
    override val mpesaMessage: String,
    override val time: Long,
    @ColumnInfo(defaultValue = "PENDING")
    override val status: TransactionStatus,
) : Transaction