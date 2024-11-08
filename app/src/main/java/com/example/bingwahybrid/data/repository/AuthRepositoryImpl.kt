package com.example.bingwahybrid.data.repository

import android.util.Log
import com.example.bingwahybrid.data.local.dao.AgentDao
import com.example.bingwahybrid.data.model.Agent
import com.example.bingwahybrid.data.local.entity.AgentEntity
import com.example.bingwahybrid.data.remote.api.request.SignUpRequest
import com.example.bingwahybrid.data.remote.api.ApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

class AuthRepositoryImpl(
    private val agentDao: AgentDao,
    private val prefsRepository: PrefsRepository,
    private val apiService: ApiService,
) : AuthRepository {

    private val _agent = MutableStateFlow<Agent?>(null)
    override val agent: StateFlow<Agent?> = _agent

    override suspend fun registerUser(
        fullName: String,
        phoneNumber: String,
        email: String,
        pin: String,
    ) {

        val agent = AgentEntity(
            fullName = fullName,
            phoneNumber = phoneNumber,
            email = email,
            pin = pin
        )

        val signUpRequest = SignUpRequest(
            name = fullName,
            email = email,
            phone = phoneNumber,
            pin = pin
        )
        try {
            apiService.signUp(signUpRequest)
            agentDao.createAgent(agent)
            prefsRepository.saveAgentId(agent.id)
            _agent.value = agent
        } catch (e: Exception) {
            throw Exception("Error: ${e.message}")
        }
    }

    override suspend fun loginUser(email: String, pin: String) {
        val agentId = prefsRepository.getAgentId()
            ?: throw Exception("Agent ID missing. Make sure you have an account first")
        val agent = agentDao.getAgent(agentId) ?: throw Exception("Agent not found")

        if (agent.email != email) throw Exception("Invalid email")
        if (agent.pin != pin) throw Exception("Invalid pin")
        _agent.value = agent
    }

    override suspend fun verifyPin(agentId: UUID, pin: String) {
        val agent = agentDao.getAgent(agentId) ?: throw Exception("Agent not found")

        if (agent.pin != pin) throw Exception("Invalid pin")
        _agent.value = agent
    }

    override suspend fun fetchAgent() {
        val agentId =
            prefsRepository.getAgentId() ?: throw Exception("Agent ID missing. Please login again")
        val agent = agentDao.getAgent(agentId) ?: throw Exception("Agent not found")
        _agent.value = agent
    }

    override suspend fun isUserLoggedIn(): Boolean {
        return prefsRepository.isUserLoggedIn()
    }

    override suspend fun logoutUser(): Boolean {
        prefsRepository.savePin(null)
        prefsRepository.saveAgentId(null)
        _agent.value = null
        return true
    }

    override suspend fun updateProfile(
        fullName: String,
        phoneNumber: String,
        email: String,
        pin: String,
    ) {
        val agentId =
            prefsRepository.getAgentId() ?: throw Exception("Agent ID missing. Please login again")
        val agent = agentDao.getAgent(agentId) ?: throw Exception("Agent not found")
        agentDao.updateAgentFullName(agent.id, fullName)
        agentDao.updateAgentPhoneNumber(agent.id, phoneNumber)
        agentDao.updateAgentEmail(agent.id, email)
        agentDao.updateAgentPin(agent.id, pin)

        val updatedAgent = agentDao.getAgent(agentId) ?: throw Exception("Agent not found")
        _agent.value = updatedAgent
    }

    override suspend fun sendOtp() {
        Log.d("AuthRepositoryImpl", "OTP sent")
    }

    override suspend fun verifyOtp(otp: String) {
        // Simulate OTP verification
        if (otp != "123456") throw Exception("Invalid OTP")
    }
}