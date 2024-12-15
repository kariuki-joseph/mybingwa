package com.example.bingwahybrid.data.remote.api.response

import com.example.bingwahybrid.domain.model.SiteLinkAccountType

data class SiteLinkResponse(
    val siteLinkId: String,
    val siteLinkUrl: String,
    val siteName: String,
    val accountType: SiteLinkAccountType,
    val accountNumber: String,
)