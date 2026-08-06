package com.onebingwa.app.data.remote.api.request

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class RedeemCouponRequest(
    val couponCode: String,
    val featureCode: String
) 