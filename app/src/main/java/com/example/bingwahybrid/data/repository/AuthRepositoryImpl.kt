package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.dao.AgentDao
import com.example.bingwahybrid.data.models.Agent
import com.example.bingwahybrid.data.models.AgentEntity
import com.example.bingwahybrid.utils.Constants
import java.util.UUID

class AuthRepositoryImpl(
    private val agentDao: AgentDao,
    private val prefsRepository: PrefsRepository
): AuthRepository {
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

        agentDao.createAgent(agent)
        prefsRepository.saveAgentId(agent.id)
    }

    override suspend fun loginUser(email: String, pin: String) {
        val agentId = prefsRepository.getAgentId() ?: throw Exception("Agent ID missing. Make sure you have an account first")
        val agent = agentDao.getAgent(agentId) ?: throw Exception("Agent not found")

        if (agent.email != email) throw Exception("Invalid email")
        if (agent.pin != pin) throw Exception("Invalid pin")
    }

    override suspend fun verifyPin(agentId: UUID, pin: String) {
        val agent = agentDao.getAgent(agentId) ?: throw Exception("Agent not found")

        if (agent.pin != pin) throw Exception("Invalid pin")
    }

    override suspend fun getAgent(): Agent {
        val agentId = prefsRepository.getAgentId() ?: throw Exception("Agent ID missing. Please login again")
        val agent = agentDao.getAgent(agentId) ?: throw Exception("Agent not found")
        return agent
    }

    override suspend fun isUserLoggedIn(): Boolean {
        return prefsRepository.isUserLoggedIn()
    }

    override suspend fun logoutUser(): Boolean {
        prefsRepository.savePin(Constants.EMPTY_STRING)
        return true
    }

    override suspend fun updateProfile(
        fullName: String,
        phoneNumber: String,
        email: String,
        pin: String,
    ) {
        val agentId = prefsRepository.getAgentId() ?: throw Exception("Agent ID missing. Please login again")
        val agent = agentDao.getAgent(agentId) ?: throw Exception("Agent not found")
        agentDao.updateAgentFullName(agent.id, fullName)
        agentDao.updateAgentPhoneNumber(agent.id, phoneNumber)
        agentDao.updateAgentEmail(agent.id, email)
        agentDao.updateAgentPin(agent.id, pin)
    }
}