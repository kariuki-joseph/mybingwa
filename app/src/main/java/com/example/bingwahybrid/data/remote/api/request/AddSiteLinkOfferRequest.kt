package com.example.bingwahybrid.data.remote.api.request

import com.example.bingwahybrid.domain.enums.OfferTag
import com.example.bingwahybrid.domain.enums.OfferType
import com.google.gson.annotations.SerializedName

data class AddSiteLinkOfferRequest (
    val offerId: String,
    val name: String,
    val ussdCode: String,
    val price: Int,
    val tag: OfferTag? = null,
    val type: OfferType
)