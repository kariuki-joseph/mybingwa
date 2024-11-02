package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.models.Agent
import java.util.UUID

interface AuthRepository {
    suspend fun registerUser(
        fullName: String,
        phoneNumber: String,
        email: String,
        pin: String,
    )
    suspend fun loginUser(email: String, pin: String)
    suspend fun verifyPin(agentId: UUID, pin: String)
    suspend fun getAgent(): Agent
    suspend fun isUserLoggedIn(): Boolean
    suspend fun logoutUser(): Boolean
    suspend fun updateProfile(fullName: String, phoneNumber: String, email: String, pin: String)
}