package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.repository.AgentCommissionRepository
import javax.inject.Inject

class GetCommissionForDateUseCase @Inject constructor(
    private val agentCommissionRepository: AgentCommissionRepository,
) {
    suspend operator fun invoke(date: String): Double {
        return agentCommissionRepository.getCommissionForDate(date)
    }
}