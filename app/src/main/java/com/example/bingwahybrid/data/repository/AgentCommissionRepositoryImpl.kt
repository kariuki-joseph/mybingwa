package com.example.bingwahybrid.data.repository

import android.util.Log
import com.example.bingwahybrid.data.local.dao.AgentCommissionDao
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.domain.model.AgentCommission
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.repository.AgentCommissionRepository
import com.example.bingwahybrid.domain.utils.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "AgentCommissionRepositoryImpl"

class AgentCommissionRepositoryImpl(
    private val agentCommissionDao: AgentCommissionDao,
) : AgentCommissionRepository {
    private val _agentCommissions = MutableStateFlow<List<AgentCommission>>(emptyList())
    override val agentCommissions: StateFlow<List<AgentCommission>> =
        _agentCommissions.asStateFlow()

    override suspend fun addCommission(commission: AgentCommission) {
        val commissionExists = agentCommissionDao.getCommissionForDate(commission.date) != null
        if (commissionExists) {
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

    override fun getCommissionForOffer(offer: Offer): Double {
        try {
            val eligibleCommissionsMap = mapOf(
                Constants.OFFER_ID_1 to 5.0,
                Constants.OFFER_ID_2 to 5.0,
                Constants.OFFER_ID_3 to 30.0,
                Constants.OFFER_ID_4 to 70.0,
                Constants.OFFER_ID_5 to 2.0,
                Constants.OFFER_ID_6 to 2.0,
                Constants.OFFER_ID_7 to 9.9,
                Constants.OFFER_ID_8 to 5.5,
            )
            return eligibleCommissionsMap[offer.id.toString()]
                ?: throw IllegalArgumentException("Offer '${offer.name}' not eligible for commission")
        } catch (e: Exception) {
            Log.e(TAG, "getCommissionForOfferId", e)
            throw e
        }
    }

    override suspend fun fetchCommissionForDates(dates: List<String>): List<AgentCommission> {
        val agentCommissions = dates.map { date ->
            agentCommissionDao.getCommissionForDate(date)?.toDomain() ?: AgentCommission(date, 0.0)
        }
        _agentCommissions.value = agentCommissions
        return agentCommissions
    }
}