package com.onebingwa.app.kubelet.domain

import kotlin.math.roundToInt

/** Device-global observations (phone/SIM). Updates independently of node reports. */
data class DeviceReport(
    val batteryLevel: Double,
    val runningState: RunningState,
    val airtimeBalance: Double? = null,
) {
    fun isDelta(previous: DeviceReport?): Boolean {
        if (previous == null) return true
        if (runningState != previous.runningState) return true
        val airtime = airtimeBalance
        if (airtime != null && airtime != previous.airtimeBalance) return true
        if (batteryPercent() != previous.batteryPercent()) return true
        return false
    }

    fun batteryPercent(): Int =
        batteryLevel.roundToInt().coerceIn(0, 100)
}
