package com.onebingwa.app.data.remote.api.request

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class StkRequest(
    val phone: String,
    val amount: Int,
)