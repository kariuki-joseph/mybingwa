package com.onebingwa.app.kubelet.infrastructure.dto

import com.onebingwa.app.proguard.KeepApiModel

@KeepApiModel
data class DeviceReportRequest(
    val batteryLevel: Double,
    val runningState: String,
    val airtimeBalance: Double? = null,
)
