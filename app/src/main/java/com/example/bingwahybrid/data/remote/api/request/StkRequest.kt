package com.example.bingwahybrid.data.remote.api.request

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class StkRequest(
    val phone: String,
    val amount: Int,
)