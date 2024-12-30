package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.AgentCommission

interface AgentCommissionRepository {
    suspend fun addCommission(commission: AgentCommission)
    suspend fun getCommissionForDate(date: String): Double
    suspend fun getCommissions(): List<AgentCommission>
}