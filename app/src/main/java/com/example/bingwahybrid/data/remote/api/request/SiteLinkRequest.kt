package com.example.bingwahybrid.data.remote.api.request

import com.example.bingwahybrid.domain.model.SiteLinkAccountType

data class SiteLinkRequest(
    val siteName: String,
    val accountType: SiteLinkAccountType,
    val accountNumber: String
)