package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.models.Agent
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

interface AuthRepository {
    val agent: StateFlow<Agent?>

    suspend fun registerUser(
        fullName: String,
        phoneNumber: String,
        email: String,
        pin: String,
    )
    suspend fun loginUser(email: String, pin: String)
    suspend fun verifyPin(agentId: UUID, pin: String)
    suspend fun fetchAgent()
    suspend fun isUserLoggedIn(): Boolean
    suspend fun logoutUser(): Boolean
    suspend fun updateProfile(fullName: String, phoneNumber: String, email: String, pin: String)
    suspend fun sendOtp()
    suspend fun verifyOtp(otp: String)
}