package com.example.bingwahybrid.domain.model

import com.example.bingwahybrid.domain.enums.SiteLinkAccountType

data class SiteLink(
    val id: String,
    val siteName: String,
    val url: String,
    val accountType: SiteLinkAccountType = SiteLinkAccountType.TILL,
    val accountNumber: String,
    val isActive: Boolean = false
)