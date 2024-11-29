package com.example.bingwahybrid.data.remote.api.request

import com.example.bingwahybrid.data.enums.OfferType

data class AddSiteLinkOfferRequest (
    val name: String,
    val ussdCode: String,
    val price: Int,
    val type: OfferType
)