package com.onebingwa.app.data.sitelink.requests

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class UpdateSiteLinkRequest(
    val siteLinkId: String,
    val siteName: String,
    val accountType: String,
    val accountNumber: String,
    val username: String? = null
)