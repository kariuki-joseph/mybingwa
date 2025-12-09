package com.example.bingwahybrid.data.features.response

import com.google.gson.annotations.SerializedName

data class FeatureResponse(
    @SerializedName("_id")
    val id: String,
    val code: String,
    val name: String,
    val description: String,
    val requiresPurchase: Boolean,
    val isActive: Boolean,
)
