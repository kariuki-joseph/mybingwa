package com.example.bingwahybrid.data.remote.api.request

import com.example.bingwahybrid.domain.model.SiteLinkAccountType

data class SiteLinkRequest(
    val sitename: String,
    val till: String,
    val accountType: SiteLinkAccountType
)