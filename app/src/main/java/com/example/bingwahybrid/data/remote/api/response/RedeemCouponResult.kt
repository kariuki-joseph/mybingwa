package com.example.bingwahybrid.data.remote.api.response

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class RedeemCouponResult(
    val durationHours: Double,
    val name: String
)