package com.example.bingwahybrid.data.remote.api.request

data class UpdateSiteLinkRequest(
    val siteLinkId: String,
    val siteName: String,
    val accountType: String,
    val accountNumber: String,
    val username: String? = null
)