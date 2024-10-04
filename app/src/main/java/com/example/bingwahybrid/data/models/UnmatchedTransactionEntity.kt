package com.example.bingwahybrid.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bingwahybrid.data.enums.TransactionStatus

@Entity(tableName = "unmatched_transactions")
data class UnmatchedTransactionEntity(
    @PrimaryKey(autoGenerate = true)
    override val id: Int = 0,
    override val customerId: Int,
    val amount: Int,
    override val time: Long,
    override val mpesaMessage: String,
    override val offerId: Int = 0,
    override val status: TransactionStatus = TransactionStatus.FAILED
): Transaction