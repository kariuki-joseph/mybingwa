package com.example.bingwahybrid.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "auto_replies")
data class AutoReplyEntity(
    @PrimaryKey val type: String,
    val title: String,
    val message: String,
    val isActive: Boolean = false,
)
