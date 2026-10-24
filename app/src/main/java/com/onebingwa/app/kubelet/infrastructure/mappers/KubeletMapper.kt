package com.onebingwa.app.kubelet.infrastructure.mappers

import com.onebingwa.app.kubelet.domain.DeviceReport
import com.onebingwa.app.kubelet.domain.NodeReport
import com.onebingwa.app.kubelet.infrastructure.dto.DeviceReportRequest
import com.onebingwa.app.kubelet.infrastructure.dto.NodeReportItemRequest
import com.onebingwa.app.kubelet.infrastructure.dto.NodeReportRequest

fun DeviceReport.toRequest() = DeviceReportRequest(
    batteryLevel = batteryLevel,
    runningState = runningState.name,
    airtimeBalance = airtimeBalance,
)

fun List<NodeReport>.toRequest() = NodeReportRequest(
    nodeReports = map { node ->
        NodeReportItemRequest(
            clusterId = node.clusterId,
            busy = node.busy,
            capabilities = node.capabilities,
            queuedTransactions = node.queuedTransactions,
        )
    },
)