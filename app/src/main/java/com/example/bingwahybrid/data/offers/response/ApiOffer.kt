package com.example.bingwahybrid.data.offers.response

import com.example.bingwahybrid.domain.enums.OfferSettingKey
import com.example.bingwahybrid.domain.offers.enums.OfferTag
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.google.gson.annotations.SerializedName

data class ApiOffer(
    @SerializedName("_id")
    val id: String,
    val name: String,
    val ussdCode: String,
    val price: Int,
    val type: OfferType,
    val tag: OfferTag? = null,
    val autoReschedule: Boolean = true,
    val isActive: Boolean = true,
    val settings: Map<OfferSettingKey, String> = emptyMap(),
    val relayDevice: String? = null,
)