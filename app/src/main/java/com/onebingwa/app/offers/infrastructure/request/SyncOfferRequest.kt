package com.onebingwa.app.offers.infrastructure.request

import com.onebingwa.app.core.proguard.KeepApiModel
import com.onebingwa.app.offers.domain.enums.OfferTag
import com.onebingwa.app.offers.domain.enums.OfferType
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