package com.example.bingwahybrid.domain.auth.models

import com.example.bingwahybrid.core.proguard.KeepApiModel
import java.util.UUID

@KeepApiModel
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