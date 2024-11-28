package com.example.bingwahybrid.data.remote.api.response

import com.google.gson.annotations.SerializedName

data class SiteLinkResponse(
    @SerializedName("_id")
    val id: String,
    val siteLinkUrl: String,
    val siteName: String,
)