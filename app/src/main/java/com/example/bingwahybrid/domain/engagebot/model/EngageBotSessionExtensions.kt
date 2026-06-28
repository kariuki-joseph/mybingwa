package com.example.bingwahybrid.domain.engagebot.model

import com.example.bingwahybrid.domain.model.AutoReplyPlaceHolder
import com.example.bingwahybrid.domain.offers.repository.OfferRepository

fun EngageBotSession.isTopUpSession(): Boolean = isTopUp

fun EngageBotSession.requiredTopUpAmount(): Int {
    val targetPrice = transaction.offer?.price ?: return 0
    return (targetPrice - engagedAmount).coerceAtLeast(0)
}

fun EngageBotSession.topUpMessageValues(): Map<String, String> {
    val topUpAmount = requiredTopUpAmount().toString()
    return AutoReplyPlaceHolder.buildValueMap(transaction).toMutableMap().apply {
        put("topUpAmount", topUpAmount)
        put("top_up_amount", topUpAmount)
        put("amount", engagedAmount.toString())
    }
}

suspend fun EngageBotSession.isTopUpSession(
    additionalAmount: Int,
    offerRepository: OfferRepository
): Boolean {
    if (!isTopUp) return false
    if (additionalAmount <= 0) return false
    return offerRepository.getOfferByPrice(engagedAmount + additionalAmount) != null
}
