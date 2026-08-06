package com.onebingwa.app.domain.sitelink.model

import com.onebingwa.app.domain.sitelink.enums.SiteLinkAccountType

data class SiteLink(
    val id: String,
    val siteName: String,
    val url: String,
    val accountType: SiteLinkAccountType = SiteLinkAccountType.TILL,
    val accountNumber: String,
    val isActive: Boolean = false,
    val username: String? = null
)