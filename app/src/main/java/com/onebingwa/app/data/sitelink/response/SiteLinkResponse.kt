package com.onebingwa.app.data.sitelink.response

import com.onebingwa.app.core.proguard.KeepApiModel
import com.onebingwa.app.domain.sitelink.enums.SiteLinkAccountType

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