package com.example.bingwahybrid.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "unmatched_transactions")
data class UnmatchedTransaction(
    @PrimaryKey val id: Int,
    val customerId: Int,
    val amount: Int,
    val time: String,
    val mpesaMessage: String
)