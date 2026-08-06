package com.onebingwa.app.data.offers.request

import com.onebingwa.app.core.proguard.KeepApiModel
import com.onebingwa.app.domain.offers.enums.OfferTag
import com.onebingwa.app.domain.offers.enums.OfferType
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