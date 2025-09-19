package com.example.bingwahybrid.data.sitelink.response

import com.example.bingwahybrid.domain.enums.OfferSettingKey
import com.example.bingwahybrid.domain.offers.enums.OfferTag
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.offers.model.OfferSetting
import com.google.gson.annotations.SerializedName

data class SiteLinkDetailsResponse(
    val siteDetails: SiteDetails,
    val offers: List<OfferRemote>,
)

data class SiteDetails(
    val siteName: String,
    val isActive: Boolean,
)

data class OfferRemote(
    @SerializedName("_id")
    val id: String,
    val name: String,
    val ussdCode: String,
    val price: Int,
    val type: OfferType,
    val tag: OfferTag?,
    val settings: Map<OfferSettingKey, String>,
    val autoReschedule: Boolean,
    val isActive: Boolean,
    val relayDevice: String?,
    val createdAt: String,
    val updatedAt: String,
)