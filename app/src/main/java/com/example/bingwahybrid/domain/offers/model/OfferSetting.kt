package com.example.bingwahybrid.domain.offers.model

import com.example.bingwahybrid.domain.enums.OfferSettingKey
import java.util.UUID

data class OfferSetting(
    val id: Long = 0,
    val offerId: UUID,
    val key: OfferSettingKey,
    val value: String,
    val updatedAt: Long = System.currentTimeMillis()
)