package com.example.bingwahybrid.domain.model

data class SiteLink(
    val id: String,
    val siteName: String,
    val url: String,
    val accountType: SiteLinkAccountType = SiteLinkAccountType.TILL,
    val accountNumber: String,
)