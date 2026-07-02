package com.example.bingwahybrid.data.auth.repository

import android.util.Log
import com.example.bingwahybrid.data.auth.exeptions.AgentIdNotFoundException
import com.example.bingwahybrid.data.local.dao.AgentDao
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.auth.mappers.toAuthDetails
import com.example.bingwahybrid.data.auth.mappers.toDomain
import com.example.bingwahybrid.data.auth.mappers.toEntity
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.data.auth.requests.ResendOtpRequest
import com.example.bingwahybrid.data.auth.requests.SignInRequest
import com.example.bingwahybrid.data.auth.requests.SignUpRequest
import com.example.bingwahybrid.data.auth.requests.UpdateProfileRequest
import com.example.bingwahybrid.data.auth.requests.VerifyOtpRequest
import com.example.bingwahybrid.data.auth.requests.UpdatePinRequest
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.auth.models.Agent
import com.example.bingwahybrid.domain.auth.models.AuthDetails
import com.example.bingwahybrid.domain.auth.models.AuthToken
import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import com.example.bingwahybrid.infrastructure.security.JwtParser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlin.collections.emptySet

private const val TAG = "AuthRepositoryImpl"

class AuthRepositoryImpl(
    private val agentDao: AgentDao,
    private val settingsRepository: SettingsRepository,
    private val apiService: ApiService,
    private val tokenRepository: TokenRepository,
    private val jwtParser: JwtParser,
) : AuthRepository {
    private val _agent = MutableStateFlow<Agent?>(null)
    override val agent: StateFlow<Agent?> = _agent

    override val currentUserGroups: Flow<Set<String>> =
        tokenRepository.accessTokenFlow
            .map { token ->
                if (token.isNullOrBlank()) emptySet()
                else jwtParser.extractGroups(token)
            }

    override suspend fun getCurrentUserGroups(): Set<String> {
        return tokenRepository.getAccessToken()?.let { jwtParser.extractGroups(it) }?.toSet()
            ?: emptySet()
    }

    override suspend fun registerAgent(agent: Agent) {
        val signUpRequest = SignUpRequest(
            name = agent.firstName + " " + agent.lastName,
            email = agent.email,
            phone = agent.phoneNumber,
            pin = agent.pin ?: "",
        )
        try {
            val response = apiService.signUp(signUpRequest)
            if (!response.isSuccessful) {
                throw Exception(
                    response.errorBody().toApiError()?.message
                        ?: "Error creating your account. Please try again"
                )
            }
            val token = response.body()?.data?.token
            if (token.isNullOrEmpty()) {
                throw Exception("Couldn't get registration token. Please try again")
            }
            tokenRepository.saveAccessToken(token)
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun saveAgent(agent: Agent) {
        agentDao.deleteAgent(agent.toEntity()) // there can only be one logged in agent at a time
        agentDao.createAgent(agent.toEntity())
        _agent.value = agentDao.getAgent(agent.id)?.toDomain()
    }

    override suspend fun getMyProfile(): Agent {
        val response = apiService.getMyProfile()
        if (!response.isSuccessful) {
            val message = response.errorBody()?.toApiError()?.message
                ?: "Unable to fetch profile at the moment. Please try again later"
            throw Exception(message)
        }
        val apiAgent = response.body()?.data
            ?: throw Exception("Unable to get your profile at the moment. Please try again later")

        return apiAgent.toDomain()
    }

    override suspend fun loginUser(email: String, pin: String): AuthDetails {
        val request = SignInRequest(email, pin)
        try {
            val response = apiService.signIn(request)
            if (!response.isSuccessful) {
                throw Exception(
                    response.errorBody()?.toApiError()?.message ?: "Invalid email or PIN"
                )
            }

            if (response.body() == null) {
                throw Exception("Null body received")
            }

            val signInResponse = response.body()?.data
            signInResponse?.agent?.toDomain()
                ?: throw Exception("Couldn't get complete agent info. Please log in again")

            val apiAgent = signInResponse.agent
            if (apiAgent.isSuspended) {
                throw Exception("Your account seems not to be active. Please contact admin for assistance")
            }

            return signInResponse.toAuthDetails()
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun getLoggedInAgent(): Agent {
        try {
            val agentId = settingsRepository.getSetting(AppSetting.AGENT_ID)
            if (agentId.isEmpty()) throw AgentIdNotFoundException("Seems you have been logged out")
            val agent = agentDao.getAgent(UUID.fromString(agentId))?.toDomain()
                ?: throw Exception("Agent not found")
            _agent.value = agent
            return agent
        } catch (e: Exception) {
            Log.e(TAG, "fetchAgent", e)
            throw e
        }
    }

    override suspend fun logoutUser() {
        try {
            val agent = getLoggedInAgent()
            agentDao.deleteAgent(agent.toEntity())
            _agent.value = null
        } catch (e: AgentIdNotFoundException) {
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun updateAgentRemote(agent: Agent) {
        try {
            val updateProfileRequest = UpdateProfileRequest(
                name = agent.firstName + " " + agent.lastName,
                email = agent.email,
                phone = agent.phoneNumber,
            )

            val response =
                apiService.updateProfile(agent.id.toString(), request = updateProfileRequest)

            if (!response.isSuccessful) {
                val errorMessage = response.errorBody().toApiError()?.message
                    ?: "Unable to update your profile at the moment. Please try again later"
                throw Exception(errorMessage)
            }
        } catch (e: Exception) {
            Log.e(TAG, e.toString())
            throw e
        }
    }

    override suspend fun sendOtp(email: String) {
        val resendOtpRequest = ResendOtpRequest(email = email)
        try {
            val response = apiService.resendOtp(resendOtpRequest)
            if (!response.isSuccessful) {
                throw Exception(
                    response.errorBody()?.toApiError()?.message
                        ?: "Unable to resend OTP at this time. Please try again later"
                )
            }
            val token = response.body()?.data?.token
                ?: throw Exception("Invalid OTP response, please try again later")
            tokenRepository.saveAccessToken(token)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to verify OTP ${e.message}")
            throw e
        }
    }

    override suspend fun verifyOtp(otp: String): AuthToken {
        val otpRequest = VerifyOtpRequest(otp = otp)
        try {
            val response = apiService.verifyOtp(otpRequest)
            if (!response.isSuccessful) {
                throw Exception(
                    response.errorBody()?.toApiError()?.message
                        ?: "Unable to verify OTP this time. Please try again later"
                )
            }

            val data = response.body()?.data
                ?: throw Exception("An error occurred verifying OTP. Please try again")

            return data
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun updateAgentPin(pin: String) {
        val request = UpdatePinRequest(pin)
        try {
            val response = apiService.updatePin(request)
            if (!response.isSuccessful) {
                throw Exception(
                    response.errorBody().toApiError()?.message
                        ?: "Error resetting PIN. Please try again"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "updateAgentPin", e)
            throw e
        }
    }
}