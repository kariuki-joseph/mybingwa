package com.onebingwa.app.kubelet.domain

/**
 * Per-cluster node observations for (deviceId, clusterId).
 * Updates independently of device-global reports.
 */
data class NodeReport(
    val clusterId: String,
    val busy: Boolean,
    val capabilities: List<String>,
    val queuedTransactions: Double,
) {
    fun isDelta(previous: NodeReport?): Boolean {
        if (previous == null) return true
        if (busy != previous.busy) return true
        if (capabilities != previous.capabilities) return true
        return false
    }
}
