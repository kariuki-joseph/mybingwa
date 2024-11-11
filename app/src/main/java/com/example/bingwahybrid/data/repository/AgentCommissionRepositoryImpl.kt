package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.local.dao.AgentCommissionDao
import com.example.bingwahybrid.data.local.entity.AgentCommissionEntity
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.domain.model.AgentCommission
import com.example.bingwahybrid.domain.repository.AgentCommissionRepository

class AgentCommissionRepositoryImpl(
    private val agentCommissionDao: AgentCommissionDao,
) : AgentCommissionRepository {
    override suspend fun addCommission(amount: Int) {
        agentCommissionDao.insertCommission(AgentCommissionEntity(amount = amount))
    }

    override suspend fun getCommissions(): List<AgentCommission> {
        return agentCommissionDao.getAllCommissions().map { it.toDomain() }
    }

    override suspend fun getCommissionBetween(
        startTime: Long,
        endTime: Long,
    ): List<AgentCommission> {
        return agentCommissionDao.getCommissionBetween(startTime, endTime).map { it.toDomain() }
    }

}