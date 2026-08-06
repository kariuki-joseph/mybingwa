package com.onebingwa.app.data.sitelink.requests

import com.onebingwa.app.core.proguard.KeepApiModel
import com.onebingwa.app.domain.sitelink.enums.SiteLinkAccountType

@KeepApiModel
data class CreateSiteLinkRequest(
    val siteName: String,
    val accountType: SiteLinkAccountType,
    val accountNumber: String,
    val username: String,
)