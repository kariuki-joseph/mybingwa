package com.example.bingwahybrid.data.offers.request

import com.example.bingwahybrid.domain.enums.OfferSettingKey
import com.example.bingwahybrid.domain.offers.enums.OfferTag
import com.example.bingwahybrid.domain.offers.enums.OfferType
import java.util.UUID

data class UpdateOfferRequest(
    val name: String,
    val ussdCode: UUID,
    val price: Int,
    val type: OfferType,
    val tag: OfferTag? = null,
    val autoReschedule: Boolean = true,
    val isActive: Boolean = true,
    val settings: Map<OfferSettingKey, String> = emptyMap(),
    val relayDevice: String? = null,
)