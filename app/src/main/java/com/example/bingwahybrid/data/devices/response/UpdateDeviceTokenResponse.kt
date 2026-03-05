package com.example.bingwahybrid.data.devices.response

data class UpdateDeviceTokenResponse(
    val name: String,
    val connectId: String,
    val fcmToken: String
)