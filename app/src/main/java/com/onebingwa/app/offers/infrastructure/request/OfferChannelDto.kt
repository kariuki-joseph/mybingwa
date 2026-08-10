package com.onebingwa.app.offers.infrastructure.request

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class OfferChannelDto(
    val channel: String
)
