package com.onebingwa.app.kubelet.application.ports.outbound

import com.onebingwa.app.kubelet.domain.DeviceReport
import com.onebingwa.app.kubelet.domain.NodeReport

interface KubeletReportPort {
    suspend fun reportDevice(report: DeviceReport)

    suspend fun reportNodes(reports: List<NodeReport>)

    suspend fun renewPresenceLease()
}
