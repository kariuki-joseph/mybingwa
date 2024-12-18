package com.example.bingwahybrid.data.repository

import android.util.Log
import com.example.bingwahybrid.data.local.dao.AgentDao
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.mappers.toAuthDetails
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.data.remote.api.request.ResendOtpRequest
import com.example.bingwahybrid.data.remote.api.request.SignInRequest
import com.example.bingwahybrid.data.remote.api.request.SignUpRequest
import com.example.bingwahybrid.data.remote.api.request.UpdateProfileRequest
import com.example.bingwahybrid.data.remote.api.request.VerifyOtpRequest
import com.example.bingwahybrid.domain.model.Agent
import com.example.bingwahybrid.domain.model.AuthDetails
import com.example.bingwahybrid.domain.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.repository.SiteLinkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

private const val TAG = "AuthRepositoryImpl"

class AuthRepositoryImpl(
    private val agentDao: AgentDao,
    private val prefsRepository: PrefsRepository,
    private val apiService: ApiService,
    private val siteLinkRepository: SiteLinkRepository,
) : AuthRepository {

    private val _agent = MutableStateFlow<Agent?>(null)
    override val agent: StateFlow<Agent?> = _agent

    override suspend fun registerAgent(agent: Agent) {
        val signUpRequest = SignUpRequest(
            name = agent.firstName + " " + agent.lastName,
            email = agent.email,
            phone = agent.phoneNumber,
            pin = agent.pin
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
            prefsRepository.saveAccessToken(token)
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun saveAgent(agent: Agent) {
        agentDao.deleteAgent(agent.toEntity()) // there can only be one logged in agent at a time
        agentDao.createAgent(agent.toEntity())
    }

    override suspend fun loginUserRemote(email: String, pin: String): AuthDetails {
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


            return signInResponse.toAuthDetails()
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

    override suspend fun logoutUser() {
        try {
            val agentId = prefsRepository.getAgentId() ?: throw Exception("AgentId not found")
            val agent = agentDao.getAgent(agentId) ?: throw Exception("No agent records were found locally")
            agentDao.deleteAgent(agent)
            siteLinkRepository.getSiteLink()?.let { siteLinkRepository.deleteSiteLink(it) }
            prefsRepository.savePin(null)
            prefsRepository.saveAgentId(null)
            _agent.value = null
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun updateAgent(agent: Agent) {
        try {
            val updateProfileRequest = UpdateProfileRequest(
                name = agent.firstName + " " + agent.lastName,
                email = agent.email,
                phone = agent.phoneNumber,
                pin = agent.pin,
            )

            val response = apiService.updateProfile(agent.id.toString(), request = updateProfileRequest)

            if(!response.isSuccessful){
                val errorMessage = response.errorBody().toApiError()?.message ?: "Unable to update your profile at the moment. Please try again later"
                throw Exception(errorMessage)
            }
            // update to local if online was successful
            agentDao.updateAgent(agent.toEntity())
            _agent.value = agentDao.getAgent(agent.id)?.toDomain()
        } catch(e: Exception){
            Log.e(TAG, e.toString())
            throw e
        }
    }

    override suspend fun resendOtp(email: String) {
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
            prefsRepository.saveAccessToken(token)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to verify OTP ${e.message}")
            throw e
        }
    }

    override suspend fun verifyOtp(otp: String) {
        val otpRequest = VerifyOtpRequest(otp = otp)
        try {
            val response = apiService.verifyOtp(otpRequest)
            if (!response.isSuccessful) {
                throw Exception(
                    response.errorBody()?.toApiError()?.message
                        ?: "Unable to verify OTP at this time. Please try again later"
                )
            }
            val apiAgent = response.body()?.data
                ?: throw Exception("Could not get your account. You may need to register again")

            val agent = apiAgent.toDomain()
            agentDao.createAgent(agent.toEntity())
        } catch (e: Exception) {
            Log.e(TAG, "Failed to verify OTP ${e.message}")
            throw e
        }
    }
}