package com.example.bingwahybrid.domain.model

import com.example.bingwahybrid.domain.enums.OfferType
import java.util.UUID

data class Offer(
    val id: UUID,
    val name: String,
    val ussdCode: String,
    val price: Int,
    val type: OfferType,
    val isSiteLinked: Boolean = false
)
