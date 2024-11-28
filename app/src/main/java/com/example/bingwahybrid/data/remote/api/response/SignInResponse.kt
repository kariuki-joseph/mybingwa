package com.example.bingwahybrid.data.remote.api.response

import com.example.bingwahybrid.domain.model.SiteLinkAccountType
import com.google.gson.annotations.SerializedName

data class SignInResponse(
    val token: String,
    val agent: ApiAgent
)

data class ApiAgent(
    @SerializedName("_id")
    val id: String,
    val name: String,
    val phone: String,
    val email: String,
    val pin: String,
    @SerializedName("is_active")
    val isActive: Boolean,
    @SerializedName("is_verified")
    val isVerified: Boolean,
    @SerializedName("sitelink")
    val siteLink: ApiSiteLink?
)

data class ApiSiteLink (
    @SerializedName("_id")
    val id: String,
    val siteName: String,
    val accountType: SiteLinkAccountType,
    val accountNumber: String,
    @SerializedName("sitelinkURL")
    val siteLinkURL: String,
)