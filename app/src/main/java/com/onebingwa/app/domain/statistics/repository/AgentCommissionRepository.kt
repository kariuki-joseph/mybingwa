package com.onebingwa.app.domain.statistics.repository

import com.onebingwa.app.domain.statistics.model.AgentCommission
import com.onebingwa.app.domain.offers.model.Offer
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

interface AgentCommissionRepository {
    val agentCommissions: StateFlow<List<AgentCommission>>
    suspend fun addCommission(commission: AgentCommission)
    suspend fun fetchCommissionForDates(dates: List<String>): List<AgentCommission>
    suspend fun getCommissions(): List<AgentCommission>
    fun getCommissionForOffer(offer: Offer): Double
}