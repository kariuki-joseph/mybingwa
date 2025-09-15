package com.example.bingwahybrid.presentation.dto

import com.example.bingwahybrid.domain.enums.OfferSettingKey
import com.example.bingwahybrid.domain.offers.enums.OfferType

data class OfferDetails(
    val offerName: String = "",
    val ussdCode: String = "",
    val price: String = "",
    val type: OfferType = OfferType.DATA,
    val autoReschedule: Boolean = false,
    val isActive: Boolean = true,
    val settings: Map<OfferSettingKey, String> = emptyMap()
)