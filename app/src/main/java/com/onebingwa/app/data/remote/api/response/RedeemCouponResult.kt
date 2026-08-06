package com.onebingwa.app.data.remote.api.response

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class RedeemCouponResult(
    val durationHours: Double,
    val name: String
)