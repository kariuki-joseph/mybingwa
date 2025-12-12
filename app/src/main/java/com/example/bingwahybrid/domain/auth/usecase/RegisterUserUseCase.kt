package com.example.bingwahybrid.domain.auth.usecase

import com.example.bingwahybrid.domain.auth.models.Agent
import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import javax.inject.Inject

class RegisterUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(agent: Agent) {
        authRepository.registerAgent(agent)
    }
}