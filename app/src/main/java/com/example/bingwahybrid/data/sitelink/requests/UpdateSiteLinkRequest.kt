package com.example.bingwahybrid.data.sitelink.requests

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class UpdateSiteLinkRequest(
    val siteLinkId: String,
    val siteName: String,
    val accountType: String,
    val accountNumber: String,
    val username: String? = null
)