package com.onebingwa.app.domain.auth.repository

import com.onebingwa.app.domain.auth.models.Agent
import com.onebingwa.app.domain.auth.models.AuthDetails
import com.onebingwa.app.domain.auth.models.AuthToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val agent: StateFlow<Agent?>
    val currentUserGroups: Flow<Set<String>>
    suspend fun getCurrentUserGroups(): Set<String>
    suspend fun registerAgent(agent: Agent)
    suspend fun loginUser(email: String, pin: String): AuthDetails
    suspend fun saveAgent(agent: Agent)
    suspend fun getMyProfile(): Agent
    suspend fun updateAgentRemote(agent: Agent)
    suspend fun updateAgentPin(pin: String)
    suspend fun sendOtp(email: String)
    suspend fun verifyOtp(otp: String): AuthToken
    suspend fun getLoggedInAgent(): Agent
    suspend fun logoutUser()
}