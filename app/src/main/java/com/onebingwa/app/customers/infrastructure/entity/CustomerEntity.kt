package com.onebingwa.app.customers.infrastructure.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "customers",
    indices = [
        Index(value = ["phone"], unique = true),
    ],
)
data class CustomerEntity(
    @PrimaryKey
    val id: UUID,
    val name: String,
    val phone: String,
)
