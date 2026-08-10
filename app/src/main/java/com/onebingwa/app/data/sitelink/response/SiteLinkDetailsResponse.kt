package com.onebingwa.app.data.sitelink.response

import com.onebingwa.app.core.proguard.KeepApiModel
import com.onebingwa.app.domain.enums.OfferSettingKey
import com.onebingwa.app.offers.domain.enums.OfferTag
import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.offers.domain.model.OfferSetting
import com.google.gson.annotations.SerializedName

@KeepApiModel
data class SiteLinkDetailsResponse(
    val siteDetails: SiteDetails,
    val offers: List<OfferRemote>,
)

@KeepApiModel
data class SiteDetails(
    val siteName: String,
    val isActive: Boolean,
)

@KeepApiModel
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