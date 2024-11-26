package com.example.bingwahybrid.data.repository

import android.util.Log
import com.example.bingwahybrid.data.local.dao.AgentDao
import com.example.bingwahybrid.data.local.entity.AgentEntity
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.data.remote.api.request.SignInRequest
import com.example.bingwahybrid.data.remote.api.request.SignUpRequest
import com.example.bingwahybrid.data.remote.api.request.VerifyOtpRequest
import com.example.bingwahybrid.domain.model.Agent
import com.example.bingwahybrid.domain.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.PrefsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

private const val TAG = "AuthRepositoryImpl"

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
            _agent.value = agent.toDomain()
        } catch (e: Exception) {
            agentDao.createAgent(agent)
            prefsRepository.saveAgentId(agent.id)
        }
    }

    override suspend fun loginUserRemote(email: String, pin: String) {
        val request = SignInRequest(email, pin)
        try {
            val response = apiService.signIn(request)
            if (!response.isSuccessful) {
                throw Exception(response.errorBody()?.toApiError()?.message ?: "Invalid email or PIN" )
            }
            // login was successful. Save Agent to local
            val userId = response.body()?.data?.userId ?: ""
            val token = response.body()?.data?.token ?: ""
            if (userId.isEmpty() || token.isEmpty()) {
                throw Exception("Invalid data format received from server")
            }

            prefsRepository.saveAgentId(UUID.fromString(userId))
            prefsRepository.saveAccessToken(token)

        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun getAgentFromLocal(agentId: UUID): Agent {
        val agent =
            agentDao.getAgent(agentId) ?: throw Exception("Agent not found locally")
        return agent.toDomain()
    }

    override suspend fun verifyPin(agentId: UUID, pin: String) {
        val agent = agentDao.getAgent(agentId) ?: throw Exception("Agent not found locally")

        if (agent.pin != pin) throw Exception("Invalid pin")
        _agent.value = agent.toDomain()
    }

    override suspend fun fetchAgent() {
        val agentId =
            prefsRepository.getAgentId()
        if (agentId == null) {
            _agent.value = null
            return
        }

        val agent = agentDao.getAgent(agentId) ?: throw Exception("Agent not found")
        _agent.value = agent.toDomain()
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
        _agent.value = updatedAgent.toDomain()
    }

    override suspend fun resendOtp() {
        Log.d("AuthRepositoryImpl", "OTP sent")
    }

    override suspend fun verifyOtp(otp: String) {
        val otpRequest = VerifyOtpRequest(otp = otp)
        try {
            val response = apiService.verifyOtp(otpRequest)

            if (response.body()?.success == false) {
                throw Exception(response.body()?.msg)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to verify OTP ${e.message}")
            throw e
        }
    }
}