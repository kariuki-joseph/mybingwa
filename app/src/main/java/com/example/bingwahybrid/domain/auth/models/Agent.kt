package com.example.bingwahybrid.domain.auth.models

import java.util.UUID

data class Agent(
    val id: UUID,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val email: String,
    val pin: String? = null,
    val isActive: Boolean = false,
    val isSuspended: Boolean = false,
)