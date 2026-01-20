package com.example.bingwahybrid.data.offers.request

import com.example.bingwahybrid.core.proguard.KeepApiModel
import com.example.bingwahybrid.domain.offers.enums.OfferTag
import com.example.bingwahybrid.domain.offers.enums.OfferType
import java.util.UUID

@KeepApiModel
data class SyncOfferRequest(
    val id: UUID,
    val name: String,
    val ussdCode: String,
    val price: Int,
    val type: OfferType,
    val tag: OfferTag? = null,
    val isActive: Boolean = true
)