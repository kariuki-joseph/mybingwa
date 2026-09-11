package com.onebingwa.app.offers.domain.model

import com.onebingwa.app.domain.enums.OfferSettingKey
import java.util.UUID

data class OfferSetting(
    val id: Long = 0,
    val namespace: String = "",
    val offerId: UUID,
    val key: OfferSettingKey,
    val value: String,
    val updatedAt: Long = System.currentTimeMillis()
)