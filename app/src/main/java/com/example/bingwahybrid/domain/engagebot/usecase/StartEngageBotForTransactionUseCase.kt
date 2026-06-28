package com.example.bingwahybrid.domain.engagebot.usecase

import com.example.bingwahybrid.domain.engagebot.repository.EngageBotRepository
import com.example.bingwahybrid.domain.engagebot.model.EngageBotDefaults
import com.example.bingwahybrid.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.example.bingwahybrid.domain.model.Transaction
import javax.inject.Inject

class StartEngageBotForTransactionUseCase @Inject constructor(
    private val engageBotRepository: EngageBotRepository,
    private val engageBotSessionLifecycle: EngageBotSessionLifecycle,
) {
    suspend operator fun invoke(transaction: Transaction): Boolean {
        return try {
            val engageBot = engageBotRepository.getEngageBot()

            if (!engageBot.isActive) {
                return false
            }

            engageBotSessionLifecycle.startSession(transaction.customer, transaction)
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun startTopUpSession(
        transaction: Transaction,
        engageMessage: String?,
    ): Boolean {
        return try {
            val engageBot = engageBotRepository.getEngageBot()
            if (!engageBot.isActive) {
                return false
            }

            engageBotSessionLifecycle.startSession(
                customer = transaction.customer,
                transaction = transaction,
                engagedAmount = transaction.amount,
                engageMessage = engageMessage?.takeIf { it.isNotBlank() }
                    ?: EngageBotDefaults.TOP_UP_ENGAGE_MESSAGE,
                isTopUp = true,
            )
            true
        } catch (e: Exception) {
            false
        }
    }
}
