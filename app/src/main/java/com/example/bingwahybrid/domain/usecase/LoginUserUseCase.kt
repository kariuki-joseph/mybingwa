package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.PrefsRepository
import javax.inject.Inject

private const val TAG = "LoginUserUseCase"

class LoginUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val prefsRepository: PrefsRepository,
) {
    suspend operator fun invoke(email: String, pin: String) {
        try {
            val agentId = prefsRepository.getAgentId()
            val savedEmail = if (email.isEmpty() && agentId != null) {
                authRepository.getAgentFromLocal(agentId).email
            } else {
                email
            }

            val agent = authRepository.loginUserRemote(savedEmail, pin)
            authRepository.saveAgent(agent)
            prefsRepository.saveAgentId(agent.id)
            Log.d(TAG, "online: $agent")
            authRepository.fetchAgent()

        } catch (e: Exception) {
            Log.e(TAG, e.toString())
            e.printStackTrace()
            throw e
        }
    }
}