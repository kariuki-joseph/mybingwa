package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.local.dao.AgentCommissionDao
import com.example.bingwahybrid.data.local.entity.AgentCommissionEntity
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.domain.model.AgentCommission
import com.example.bingwahybrid.domain.repository.AgentCommissionRepository

class AgentCommissionRepositoryImpl(
    private val agentCommissionDao: AgentCommissionDao,
) : AgentCommissionRepository {
    override suspend fun addCommission(commission: AgentCommission) {
        val commissionExists = agentCommissionDao.getCommissionForDate(commission.date) != null
        if(commissionExists) {
            agentCommissionDao.incrementCommissionForDate(commission.date, commission.amount)
            return
        }
        agentCommissionDao.insertCommission(commission.toEntity())
    }

    override suspend fun getCommissions(): List<AgentCommission> {
        return agentCommissionDao.getAllCommissions().map { it.toDomain() }
    }

    override suspend fun getCommissionForDate(date: String): Double {
        val commission = agentCommissionDao.getCommissionForDate(date)
        return commission?.amount ?: 0.0
    }
}