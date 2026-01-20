package com.example.bingwahybrid.data.sitelink.response

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class UsernameAvailabilityResponse(
    val available: Boolean,
    val message: String? = null
)