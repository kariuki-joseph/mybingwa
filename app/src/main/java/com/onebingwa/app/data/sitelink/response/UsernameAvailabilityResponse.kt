package com.onebingwa.app.data.sitelink.response

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class UsernameAvailabilityResponse(
    val available: Boolean,
    val message: String? = null
)