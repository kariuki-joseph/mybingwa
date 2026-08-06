package com.onebingwa.app.domain.statistics.usecase

import com.onebingwa.app.domain.statistics.repository.AgentCommissionRepository
import com.onebingwa.app.domain.statistics.model.AgentCommission
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class GetCommissionForDatesUseCase @Inject constructor(
    private val agentCommissionRepository: AgentCommissionRepository,
) {
    val agentCommissions: StateFlow<List<AgentCommission>> =
        agentCommissionRepository.agentCommissions

    suspend operator fun invoke(dates: List<String>): StateFlow<List<AgentCommission>> {
        agentCommissionRepository.fetchCommissionForDates(dates)
        return agentCommissions
    }
}