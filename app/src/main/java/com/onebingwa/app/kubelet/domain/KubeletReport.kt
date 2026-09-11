package com.onebingwa.app.kubelet.domain

/**
 * Node status the Kubelet reports to the API server, like kubelet → kube-apiserver.
 * Extra metric keys are allowed so more signals can be added later.
 */
data class KubeletReport(
    val busy: Boolean,
    val capabilities: List<String>,
    val metrics: Map<String, Double>,
) {
    companion object {
        const val METRIC_QUEUED_TRANSACTIONS = "queuedTransactions"
        const val METRIC_AIRTIME_BALANCE = "airtimeBalance"
        const val METRIC_BATTERY_LEVEL = "batteryLevel"
    }
}
