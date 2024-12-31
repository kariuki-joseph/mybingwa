package com.example.bingwahybrid.data.repository

import androidx.compose.runtime.MutableState
import com.example.bingwahybrid.data.local.dao.AgentCommissionDao
import com.example.bingwahybrid.data.local.entity.AgentCommissionEntity
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.domain.model.AgentCommission
import com.example.bingwahybrid.domain.repository.AgentCommissionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AgentCommissionRepositoryImpl(
    private val agentCommissionDao: AgentCommissionDao,
) : AgentCommissionRepository {
    private val _agentCommissions = MutableStateFlow<List<AgentCommission>>(emptyList())
    override val agentCommissions: StateFlow<List<AgentCommission>> = _agentCommissions.asStateFlow()

    override suspend fun addCommission(commission: AgentCommission) {
        val commissionExists = agentCommissionDao.getCommissionForDate(commission.date) != null
        if(commissionExists) {
            agentCommissionDao.incrementCommissionForDate(commission.date, commission.amount)
            _agentCommissions.value = _agentCommissions.value.map {
                if (it.date == commission.date) it.copy(amount = it.amount + commission.amount) else it
            }
            return
        }
        agentCommissionDao.insertCommission(commission.toEntity())
        _agentCommissions.value += commission
    }

    override suspend fun getCommissions(): List<AgentCommission> {
        return agentCommissionDao.getAllCommissions().map { it.toDomain() }
    }

    override suspend fun fetchCommissionForDates(dates: List<String>): List<AgentCommission> {
        val agentCommissions = dates.map { date ->
            agentCommissionDao.getCommissionForDate(date)?.toDomain() ?: AgentCommission(date, 0.0)
        }
        _agentCommissions.value = agentCommissions
        return agentCommissions
    }
}