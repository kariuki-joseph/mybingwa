package com.example.bingwahybrid.data.remote.api.request

data class UpdateSiteLinkOfferRequest(
    val name: String,
    val ussdCode: String,
    val price: Int,
    val type: String,
    val tag: String?
)
