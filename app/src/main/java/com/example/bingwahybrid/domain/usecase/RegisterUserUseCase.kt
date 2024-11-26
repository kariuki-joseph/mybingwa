package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.model.Agent
import com.example.bingwahybrid.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(agent: Agent) {
        authRepository.registerAgent(agent)
    }
}