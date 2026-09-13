package com.onebingwa.app.engagebot.domain.model

import com.onebingwa.app.ports.outbound.OfferStorePort

suspend fun EngageBotSession.isTopUpSession(
    additionalAmount: Int,
    offerRepository: OfferStorePort,
): Boolean = acceptsTopUpAmount(additionalAmount, offerRepository)
