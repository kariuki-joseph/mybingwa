package com.example.bingwahybrid.data.models

import java.util.UUID

interface Agent {
    val id: UUID
    val fullName: String
    val phoneNumber: String
    val email: String
    val pin: String
}