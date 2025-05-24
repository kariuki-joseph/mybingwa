package com.example.bingwahybrid.domain.model

import com.example.bingwahybrid.domain.enums.OfferTag
import com.example.bingwahybrid.domain.enums.OfferType
import java.util.UUID

data class Offer(
    val id: UUID,
    val name: String,
    val ussdCode: String,
    val price: Int,
    val type: OfferType,
    val tag: OfferTag? = null,
    val isSiteLinked: Boolean = false,
    val autoReschedule: Boolean = true,
    val isActive: Boolean = true,
)
