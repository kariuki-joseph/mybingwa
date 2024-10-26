package com.example.bingwahybrid.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey override val id: Int,
    override val name: String,
    override val phone: String
): Customer