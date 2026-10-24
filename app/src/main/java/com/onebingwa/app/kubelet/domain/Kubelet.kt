package com.onebingwa.app.kubelet.domain

/**
 * Process on the OneBingwa node that reports status to the API server.
 * Device and node observations are separate snapshots with separate publish paths.
 */
interface Kubelet {
    fun deviceSnapshot(): DeviceReport
    fun nodeSnapshots(): List<NodeReport>
    fun invalidateAirtime()
    suspend fun reconcileAirtime(): Boolean
}
