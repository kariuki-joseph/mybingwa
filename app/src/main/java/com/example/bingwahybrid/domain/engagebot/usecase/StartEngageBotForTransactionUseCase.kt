package com.example.bingwahybrid.domain.engagebot.usecase

import com.example.bingwahybrid.domain.engagebot.repository.EngageBotRepository
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotSessionRepository
import com.example.bingwahybrid.domain.model.Transaction
import javax.inject.Inject

class StartEngageBotForTransactionUseCase @Inject constructor(
    private val engageBotRepository: EngageBotRepository,
    private val engageBotSessionRepository: EngageBotSessionRepository,
) {
    suspend operator fun invoke(transaction: Transaction): Boolean {
        return try {
            val engageBot = engageBotRepository.getEngageBot()
            
            if (!engageBot.isActive) {
                return false
            }

            val customerId = transaction.customer.stableId
            if (customerId == null) {
                return false
            }

            engageBotSessionRepository.startSession(customerId, transaction.id)
            true
        } catch (e: Exception) {
            false
        }
    }
}

