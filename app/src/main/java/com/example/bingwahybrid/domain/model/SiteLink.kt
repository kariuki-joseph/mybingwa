package com.example.bingwahybrid.domain.model

import java.util.UUID

data class SiteLink(
    val id: UUID,
    val siteName: String,
    val url: String,
    val accountType: SiteLinkAccountType = SiteLinkAccountType.TILL,
    val accountNumber: String,
)