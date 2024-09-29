package com.example.bingwahybrid.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "offers")
data class Offer(
    @PrimaryKey(autoGenerate = true) val id: Int,
    val name: String,
    val ussdCode: String,
    val price: Int,
    val validity: String
)