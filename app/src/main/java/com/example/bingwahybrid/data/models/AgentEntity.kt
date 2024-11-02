package com.example.bingwahybrid.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "agents")
data class AgentEntity(
    @PrimaryKey
    override val id: UUID = UUID.randomUUID(),
    override val fullName: String,
    override val phoneNumber: String,
    override val email: String,
    override val pin: String
): Agent