package com.onebingwa.app.domain.statistics.usecase

import android.util.Log
import com.onebingwa.app.domain.offers.enums.OfferType
import com.onebingwa.app.domain.offers.model.Offer
import com.onebingwa.app.domain.statistics.repository.AgentCommissionRepository
import com.onebingwa.app.domain.statistics.model.AgentCommission
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

private const val TAG = "IncrementAgentCommissionUseCase"

class IncrementAgentCommissionUseCase @Inject constructor(
    private val agentCommissionRepository: AgentCommissionRepository,
) {
    suspend operator fun invoke(offer: Offer?) {
        try {
            offer?.let {
                if (it.tag == null) return@let
                if (it.type != OfferType.DATA) return@let

                val currentDate = LocalDate
                    .now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))

                val commissionAmount = agentCommissionRepository.getCommissionForOffer(offer)
                val commission = AgentCommission(currentDate, commissionAmount)
                agentCommissionRepository.addCommission(commission)
            }
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }
}