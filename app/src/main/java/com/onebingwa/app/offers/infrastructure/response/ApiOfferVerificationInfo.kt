package com.onebingwa.app.offers.infrastructure.response

import com.onebingwa.app.core.proguard.KeepApiModel
import com.google.gson.annotations.SerializedName

@KeepApiModel
data class ApiOfferVerificationInfo(
    val id: String,
    @SerializedName(value = "namespace", alternate = ["group_id", "groupId"])
    val namespace: String? = null,
    @SerializedName("offer_id")
    val offerId: String? = null,
    val name: String,
    @SerializedName("ussd_code")
    val ussdCode: String,
    val type: String,
    val price: Double,
    val code: String,
    val version: Int,
    @SerializedName("max_pagination")
    val maxPagination: Int,
    val steps: List<ApiOfferStep>,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null,
)
