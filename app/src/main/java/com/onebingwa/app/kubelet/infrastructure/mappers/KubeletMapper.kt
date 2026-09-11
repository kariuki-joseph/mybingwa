package com.onebingwa.app.kubelet.infrastructure.mappers

import com.onebingwa.app.kubelet.domain.KubeletReport
import com.onebingwa.app.kubelet.infrastructure.dto.KubeletHeartbeatRequest

fun KubeletReport.toHeartbeatRequest() = KubeletHeartbeatRequest(
    busy = busy,
    capabilities = capabilities,
    metrics = metrics,
)