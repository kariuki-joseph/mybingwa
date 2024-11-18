package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.repository.AuthRepository
import javax.inject.Inject

class GetLoggedInAgentUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    val agent = authRepository.agent
    suspend operator fun invoke() {
        return authRepository.fetchAgent()
    }
}