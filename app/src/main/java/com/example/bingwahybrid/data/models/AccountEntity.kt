package com.example.bingwahybrid.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "accounts")
data class AccountEntity (
    @PrimaryKey
    override val id: UUID = UUID.randomUUID(),
    override val airtimeBalance: Int,
    override val isActive: Boolean,
    override val isSuspended: Boolean
): Account