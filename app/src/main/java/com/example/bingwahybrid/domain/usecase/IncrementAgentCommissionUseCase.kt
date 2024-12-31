package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.model.AgentCommission
import com.example.bingwahybrid.domain.repository.AgentCommissionRepository
import javax.inject.Inject

private const val TAG = "IncrementAgentCommissionUseCase"

class IncrementAgentCommissionUseCase @Inject constructor(
    private val agentCommissionRepository: AgentCommissionRepository,
) {
    suspend operator fun invoke(date: String, offerAmount: Int) {
        try {
            val roundedAmount = roundToNearestTenth(offerAmount)
            val commission = roundedAmount * 0.1
            agentCommissionRepository.addCommission(AgentCommission(date, commission))
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    private fun roundToNearestTenth(amount: Int): Int {
        return (amount + 5) / 10 * 10
    }
}