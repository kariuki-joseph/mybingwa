package com.onebingwa.app.data.offers.response

import com.onebingwa.app.core.proguard.KeepApiModel
import com.onebingwa.app.domain.enums.OfferSettingKey
import com.onebingwa.app.domain.offers.enums.OfferTag
import com.onebingwa.app.domain.offers.enums.OfferType
import com.google.gson.annotations.SerializedName

@KeepApiModel
data class ApiOffer(
    val id: String,
    val name: String,
    val ussdCode: String,
    val price: Int,
    val type: OfferType,
    val tag: OfferTag? = null,
    val autoReschedule: Boolean = true,
    val isActive: Boolean = true,
    val relayDevice: String? = null,
)