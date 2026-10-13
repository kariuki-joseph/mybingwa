package com.onebingwa.app.kubelet.infrastructure.dto

import com.onebingwa.app.proguard.KeepApiModel

@KeepApiModel
data class KubeletHeartbeatRequest(
    val busy: Boolean,
    val capabilities: List<String>,
    val metrics: Map<String, Double>,
)
