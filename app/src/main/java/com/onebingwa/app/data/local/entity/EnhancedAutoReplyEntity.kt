package com.onebingwa.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.onebingwa.app.domain.enums.AutoReplyType

@Entity(tableName = "enhanced_auto_replies")
data class EnhancedAutoReplyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val isActive: Boolean = false,
    val type: AutoReplyType,
    val amount: Int? = null,
)