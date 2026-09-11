package com.onebingwa.app.kubelet.infrastructure.dto

import com.onebingwa.app.core.proguard.KeepApiModel
import com.onebingwa.app.kubelet.domain.KubeletReport

@KeepApiModel
data class KubeletHeartbeatRequest(
    val busy: Boolean,
    val capabilities: List<String>,
    val metrics: Map<String, Double>,
)