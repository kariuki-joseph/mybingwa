package com.onebingwa.app.kubelet.infrastructure.dto

import com.onebingwa.app.proguard.KeepApiModel

@KeepApiModel
data class NodeReportItemRequest(
    val clusterId: String,
    val busy: Boolean,
    val capabilities: List<String>,
    val queuedTransactions: Double,
)

@KeepApiModel
data class NodeReportRequest(
    val nodeReports: List<NodeReportItemRequest>,
)
