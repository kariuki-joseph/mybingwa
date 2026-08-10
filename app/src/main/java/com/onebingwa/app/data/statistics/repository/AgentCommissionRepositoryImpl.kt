package com.onebingwa.app.data.statistics.repository

import android.util.Log
import com.onebingwa.app.data.local.dao.AgentCommissionDao
import com.onebingwa.app.data.features.mappers.toDomain
import com.onebingwa.app.data.devices.mappers.toDomain
import com.onebingwa.app.data.auth.mappers.toDomain
import com.onebingwa.app.data.auth.mappers.toEntity
import com.onebingwa.app.data.mappers.toDomain
import com.onebingwa.app.data.mappers.toEntity
import com.onebingwa.app.offers.infrastructure.mapper.toDomain
import com.onebingwa.app.offers.infrastructure.mapper.toEntity
import com.onebingwa.app.offers.domain.enums.OfferTag
import com.onebingwa.app.domain.statistics.model.AgentCommission
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.domain.statistics.repository.AgentCommissionRepository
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
                OfferTag.OFFER_1 to 2.5,
                OfferTag.OFFER_2 to 5.0,
                OfferTag.OFFER_3 to 5.0,
                OfferTag.OFFER_4 to 30.0,
                OfferTag.OFFER_5 to 70.0,
                OfferTag.OFFER_6 to 2.0,
                OfferTag.OFFER_7 to 2.0,
                OfferTag.OFFER_8 to 10.0,
                OfferTag.OFFER_9 to 5.5
            )
            return eligibleCommissionsMap[offer.tag] ?: 0.0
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