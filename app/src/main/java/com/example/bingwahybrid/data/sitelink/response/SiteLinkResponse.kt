package com.example.bingwahybrid.data.sitelink.response

import com.example.bingwahybrid.core.proguard.KeepApiModel
import com.example.bingwahybrid.domain.sitelink.enums.SiteLinkAccountType

@KeepApiModel
data class SiteLinkResponse(
    val id: String,
    val siteLinkId: String,
    val siteLinkUrl: String,
    val siteName: String,
    val accountType: SiteLinkAccountType,
    val accountNumber: String,
    val username: String? = null,
    val isActive: Boolean
)