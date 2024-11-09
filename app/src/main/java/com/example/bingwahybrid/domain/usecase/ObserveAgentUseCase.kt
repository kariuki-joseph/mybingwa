package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.model.Agent
import com.example.bingwahybrid.domain.repository.AuthRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class ObserveAgentUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    val agent: StateFlow<Agent?> = authRepository.agent

    suspend operator fun invoke() {
        authRepository.fetchAgent()
    }
}