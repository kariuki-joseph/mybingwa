package com.example.bingwahybrid.data.remote.api.request

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class RedeemCouponRequest(
    val couponCode: String,
    val featureCode: String
) 