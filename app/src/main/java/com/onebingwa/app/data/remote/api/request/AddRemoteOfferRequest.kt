package com.onebingwa.app.data.remote.api.request

import com.onebingwa.app.core.proguard.KeepApiModel
import com.onebingwa.app.offers.domain.enums.OfferTag
import com.onebingwa.app.offers.domain.enums.OfferType

@KeepApiModel
data class AddRemoteOfferRequest (
    val id: String,
    val name: String,
    val ussdCode: String,
    val price: Int,
    val tag: OfferTag? = null,
    val type: OfferType
)