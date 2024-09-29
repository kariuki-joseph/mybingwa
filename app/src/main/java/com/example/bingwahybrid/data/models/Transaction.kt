package com.example.bingwahybrid.data.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.bingwahybrid.data.enums.TransactionStatus

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(entity = Customer::class, parentColumns = ["id"], childColumns = ["customerId"]),
        ForeignKey(entity = Offer::class, parentColumns = ["id"], childColumns = ["offerId"])
    ],
    indices = [
        androidx.room.Index(value = ["customerId"]),
        androidx.room.Index(value = ["offerId"])
    ]
)
data class Transaction(
    @PrimaryKey val id: Int,
    val customerId: Int,
    val offerId: Int,
    val time: String,
    val mpesaMessage: String,
    val status: TransactionStatus
)