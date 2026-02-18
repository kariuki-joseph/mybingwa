package com.example.bingwahybrid.data.sitelink.requests

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class UpdateSiteLinkOfferRequest(
    val name: String,
    val ussdCode: String,
    val price: Int,
    val type: String,
    val tag: String?
)