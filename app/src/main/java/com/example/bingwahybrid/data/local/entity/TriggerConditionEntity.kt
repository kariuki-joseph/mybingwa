package com.example.bingwahybrid.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "trigger_conditions",
    indices = [Index("autoReplyId")],
    foreignKeys = [
        ForeignKey(
            entity = EnhancedAutoReplyEntity::class,
            parentColumns = ["id"],
            childColumns = ["autoReplyId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TriggerConditionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,          // Free-form type (e.g. "TRANSACTION_STATUS", "APP_STATE")
    val value: String?,        // Free-form value (e.g. "FAILED", "PAUSED", "FAILED|20")
    val autoReplyId: Long      // Links to auto-reply message
)
