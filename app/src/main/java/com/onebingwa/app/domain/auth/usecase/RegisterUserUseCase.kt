package com.onebingwa.app.domain.auth.usecase

import com.onebingwa.app.domain.auth.models.Agent
import com.onebingwa.app.domain.auth.repository.AuthRepository
import javax.inject.Inject

class RegisterUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(agent: Agent) {
        authRepository.registerAgent(agent)
    }
}