package com.onebingwa.app.data.sitelink.requests

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class UpdateSiteLinkOfferRequest(
    val name: String,
    val ussdCode: String,
    val price: Int,
    val type: String,
    val tag: String?
)