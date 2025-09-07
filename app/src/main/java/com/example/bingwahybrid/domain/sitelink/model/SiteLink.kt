package com.example.bingwahybrid.domain.sitelink.model

import com.example.bingwahybrid.domain.sitelink.enums.SiteLinkAccountType

data class SiteLink(
    val id: String,
    val siteName: String,
    val url: String,
    val accountType: SiteLinkAccountType = SiteLinkAccountType.TILL,
    val accountNumber: String,
    val isActive: Boolean = false,
    val username: String? = null
)