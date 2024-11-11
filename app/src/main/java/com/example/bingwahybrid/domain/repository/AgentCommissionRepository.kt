package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.AgentCommission

interface AgentCommissionRepository {
    suspend fun addCommission(amount: Int)
    suspend fun getCommissions(): List<AgentCommission>
    suspend fun getCommissionBetween(startTime:Long, endTime: Long): List<AgentCommission>
}