package com.example.bingwahybrid.domain.model

data class AuthDetails(
    val token: String,
    val agent: Agent,
    val siteLink: SiteLink?
)