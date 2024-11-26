package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.PrefsRepository
import javax.inject.Inject

class LoginUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val prefsRepository: PrefsRepository,
) {
    suspend operator fun invoke(email: String, pin: String) {
        val agentId = prefsRepository.getAgentId()
        if (agentId == null) {
            val agent = authRepository.loginUserRemote(email, pin)
            authRepository.saveAgent(agent)
            return
        }
        val agent = authRepository.getAgentFromLocal(agentId)
        if (agent.pin != pin) throw Exception("Wrong PIN. Please try again")
    }
}