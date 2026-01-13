package com.example.bingwahybrid.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "customers",
    indices = [
        androidx.room.Index(value = ["phone"])
    ]
)
data class CustomerEntity(
    @PrimaryKey val id: Int,
    val stableId: String? = null,
    val name: String,
    val phone: String,
    val accountBalance: Int,
    val lastPurchaseTime: Long,
    @ColumnInfo(defaultValue = "0")
    val isSavedInContacts: Boolean = false,
    @ColumnInfo(defaultValue = "0")
    val isBlackListed: Boolean = false
)