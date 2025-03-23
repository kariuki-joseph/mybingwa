package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.OfferType
import com.example.bingwahybrid.domain.model.AgentCommission
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.repository.AgentCommissionRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

private const val TAG = "IncrementAgentCommissionUseCase"

class IncrementAgentCommissionUseCase @Inject constructor(
    private val agentCommissionRepository: AgentCommissionRepository,
) {
    suspend operator fun invoke(offer: Offer?) {
        try {
            if(offer?.type == OfferType.DATA){
                val currentDate = LocalDate
                    .now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                val commission = agentCommissionRepository.getCommissionForOffer(offer)
                agentCommissionRepository.addCommission(AgentCommission(currentDate, commission))
            }
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }
}