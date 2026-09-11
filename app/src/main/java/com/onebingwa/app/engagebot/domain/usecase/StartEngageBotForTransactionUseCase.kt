package com.onebingwa.app.engagebot.domain.usecase

import com.onebingwa.app.engagebot.domain.repository.EngageBotRepository
import com.onebingwa.app.engagebot.domain.model.EngageBotDefaults
import com.onebingwa.app.engagebot.domain.lifecycle.EngageBotSessionLifecycle
import com.onebingwa.app.transactions.domain.model.Transaction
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
