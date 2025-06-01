package com.example.bingwahybrid.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "authorized_senders")
data class AuthorizedSenderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sender: String
)