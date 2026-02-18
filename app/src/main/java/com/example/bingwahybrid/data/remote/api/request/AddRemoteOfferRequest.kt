package com.example.bingwahybrid.data.remote.api.request

import com.example.bingwahybrid.core.proguard.KeepApiModel
import com.example.bingwahybrid.domain.offers.enums.OfferTag
import com.example.bingwahybrid.domain.offers.enums.OfferType

@KeepApiModel
data class AddRemoteOfferRequest (
    val id: String,
    val name: String,
    val ussdCode: String,
    val price: Int,
    val tag: OfferTag? = null,
    val type: OfferType
)