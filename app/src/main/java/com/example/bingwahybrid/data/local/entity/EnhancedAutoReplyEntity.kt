package com.example.bingwahybrid.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bingwahybrid.domain.enums.AutoReplyType

@Entity(tableName = "enhanced_auto_replies")
data class EnhancedAutoReplyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val isActive: Boolean = false,
    val type: AutoReplyType,
    val amount: Int? = null,
)