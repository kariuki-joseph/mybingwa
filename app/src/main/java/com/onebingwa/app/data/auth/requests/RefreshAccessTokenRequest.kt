package com.onebingwa.app.data.auth.requests

import com.onebingwa.app.core.proguard.KeepApiModel
import com.google.gson.annotations.SerializedName

@KeepApiModel
data class RefreshAccessTokenRequest(
    @SerializedName("refresh_token")
    val refreshToken: String,
)
