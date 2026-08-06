package com.onebingwa.app.data.remote.api.request

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class AccountHealthRequest(
    val connectId: String,
    val appVersion: String,
    val osVersion: String,
    val deviceModel: String,
    val localTime: Long,
    val limitedSubscriptionLimit: Long,
    val unlimitedSubscriptionLimit: Long,
)