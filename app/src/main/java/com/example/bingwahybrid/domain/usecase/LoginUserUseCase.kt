package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.model.AuthDetails
import com.example.bingwahybrid.domain.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.PrefsRepository
import javax.inject.Inject

private const val TAG = "LoginUserUseCase"

class LoginUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val prefsRepository: PrefsRepository,
) {
    suspend operator fun invoke(email: String, pin: String): AuthDetails {
        try {
            val agentId = prefsRepository.getAgentId()
            val savedEmail = if (email.isEmpty() && agentId != null) {
                authRepository.getAgentFromLocal(agentId).email
            } else {
                email
            }

            val authDetails = authRepository.loginUserRemote(savedEmail, pin)
            authRepository.saveAgent(authDetails.agent)
            prefsRepository.saveAgentId(authDetails.agent.id)
            prefsRepository.saveAccessToken(authDetails.token)
            authRepository.fetchAgent()
            return authDetails

        } catch (e: Exception) {
            Log.e(TAG, e.toString())
            e.printStackTrace()
            throw e
        }
    }
}