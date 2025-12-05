package com.example.bingwahybrid.data.offers.request

import com.example.bingwahybrid.domain.offers.enums.OfferTag
import com.example.bingwahybrid.domain.offers.enums.OfferType
import java.util.UUID

data class SyncOfferRequest(
    val offerId: UUID,
    val name: String,
    val ussdCode: String,
    val price: Int,
    val type: OfferType,
    val tag: OfferTag? = null,
    val autoReschedule: Boolean = true,
    val isActive: Boolean = true,
    val device: String? = null,
    val relayDevice: String? = null,
)