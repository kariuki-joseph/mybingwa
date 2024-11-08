package com.example.bingwahybrid.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bingwahybrid.data.model.Customer

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey override val id: Int,
    override val name: String,
    override val phone: String
): Customer