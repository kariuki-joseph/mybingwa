package com.onebingwa.app.kubelet.domain

import kotlin.math.roundToInt

/**
 * Node status the Kubelet reports to the API server, like kubelet → kube-apiserver.
 * Extra metric keys are allowed so more signals can be added later.
 */
data class KubeletReport(
    val busy: Boolean,
    val capabilities: List<String>,
    val metrics: Map<String, Double>,
) {
    /**
     * True when this snapshot should be posted: first observation, busy edge,
     * integer battery percent change, airtime amount change, or effective
     * capabilities change. Queue depth alone does not qualify.
     *
     * Omitting airtime (not yet dialed+parsed) is not itself a delta — only a
     * newly reportable amount vs the previous reportable amount qualifies.
     */
    fun isHeartbeatDelta(previous: KubeletReport?): Boolean {
        if (previous == null) return true
        if (busy != previous.busy) return true
        if (capabilities != previous.capabilities) return true
        val airtime = airtimeBalanceOrNull()
        if (airtime != null && airtime != previous.airtimeBalanceOrNull()) return true
        if (batteryPercent() != previous.batteryPercent()) return true
        return false
    }

    fun airtimeBalanceOrNull(): Double? = metrics[METRIC_AIRTIME_BALANCE]
    fun batteryPercent(): Int =
        (metrics[METRIC_BATTERY_LEVEL] ?: 0.0).roundToInt().coerceIn(0, 100)

    companion object {
        const val METRIC_QUEUED_TRANSACTIONS = "queuedTransactions"
        const val METRIC_AIRTIME_BALANCE = "airtimeBalance"
        const val METRIC_BATTERY_LEVEL = "batteryLevel"
    }
}
