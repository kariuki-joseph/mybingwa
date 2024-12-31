package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.AgentCommission
import kotlinx.coroutines.flow.StateFlow

interface AgentCommissionRepository {
    val agentCommissions: StateFlow<List<AgentCommission>>
    suspend fun addCommission(commission: AgentCommission)
    suspend fun fetchCommissionForDates(dates: List<String>): List<AgentCommission>
    suspend fun getCommissions(): List<AgentCommission>
}