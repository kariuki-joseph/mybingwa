package com.onebingwa.app.engagebot.domain.model

import com.onebingwa.app.engagebot.domain.EngageBotMessageTemplate
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort

fun EngageBotSession.isTopUpSession(): Boolean = isTopUp

fun EngageBotSession.requiredTopUpAmount(): Int {
    val targetPrice = transaction.offer?.price ?: return 0
    return (targetPrice - engagedAmount).coerceAtLeast(0)
}

fun EngageBotSession.topUpMessageValues(): Map<String, String> {
    val topUpAmount = requiredTopUpAmount().toString()
    return EngageBotMessageTemplate.valuesFrom(transaction).toMutableMap().apply {
        put("top_up_amount", topUpAmount)
        put("amount", engagedAmount.toString())
    }
}

suspend fun EngageBotSession.isTopUpSession(
    additionalAmount: Int,
    offerRepository: OfferStorePort
): Boolean {
    if (!isTopUp) return false
    if (additionalAmount <= 0) return false
    return offerRepository.getOfferByPrice(engagedAmount + additionalAmount) != null
}
