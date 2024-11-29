package com.example.bingwahybrid.data.remote.api.response

import com.google.gson.annotations.SerializedName

data class SubscriptionResponse(
    @SerializedName("_id")
    val id: String,
    val name: String,
    val amount: Int,
    val duration: Long,
    val description: String,
    val updatedAt: String
)