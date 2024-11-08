package com.example.bingwahybrid.data.model

import java.util.UUID

interface Agent {
    val id: UUID
    val fullName: String
    val phoneNumber: String
    val email: String
    val pin: String
}