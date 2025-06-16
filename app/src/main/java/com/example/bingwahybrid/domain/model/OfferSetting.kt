package com.example.bingwahybrid.domain.model

import com.example.bingwahybrid.domain.enums.OfferSettingKey
import java.util.UUID

data class OfferSetting(
    val id: UUID = UUID.randomUUID(),
    val offerId: UUID,
    val key: OfferSettingKey,
    val value: String,
    val updatedAt: Long = System.currentTimeMillis()
) 