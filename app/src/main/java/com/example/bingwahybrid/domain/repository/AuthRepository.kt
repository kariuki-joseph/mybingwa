package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.Agent
import com.example.bingwahybrid.domain.model.AuthDetails
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

interface AuthRepository {
    val agent: StateFlow<Agent?>

    suspend fun registerAgent(agent: Agent)
    suspend fun saveAgent(agent: Agent)
    suspend fun loginUserRemote(email: String, pin: String): AuthDetails
    suspend fun getAgentFromLocal(agentId: UUID): Agent
    suspend fun verifyPin(agentId: UUID, pin: String)
    suspend fun fetchAgent()
    suspend fun isUserLoggedIn(): Boolean
    suspend fun logoutUser()
    suspend fun updateAgent(agent: Agent)
    suspend fun resendOtp(email: String)
    suspend fun verifyOtp(otp: String)
}