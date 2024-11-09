package com.example.bingwahybrid.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.bingwahybrid.data.enums.TransactionStatus
import java.util.UUID

@Entity(
    tableName = "scheduled_transactions",
    foreignKeys = [
        ForeignKey(
            entity = TransactionEntity::class,
            parentColumns = ["id"],
            childColumns = ["transactionId"]
        )
    ],
    indices = [
        androidx.room.Index(value = ["transactionId"])
    ]
)
data class ScheduledTransactionEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val transactionId: UUID,
    val offerId: UUID,
    val amount: Int,
    val time: Long,
    val responseMessage: String = "",
    @ColumnInfo(defaultValue = "SCHEDULED")
    val status: TransactionStatus = TransactionStatus.SCHEDULED,
)