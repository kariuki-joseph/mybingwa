package com.example.bingwahybrid.data.sitelink.requests

import com.example.bingwahybrid.core.proguard.KeepApiModel
import com.example.bingwahybrid.domain.sitelink.enums.SiteLinkAccountType

@KeepApiModel
data class CreateSiteLinkRequest(
    val siteName: String,
    val accountType: SiteLinkAccountType,
    val accountNumber: String,
    val username: String,
)