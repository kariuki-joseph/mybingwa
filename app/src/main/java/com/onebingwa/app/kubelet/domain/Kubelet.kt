package com.onebingwa.app.kubelet.domain

/**
 * Process on the OneBingwa node that reports status to the API server.
 */
interface Kubelet {
    /** Cheap status snapshot for the heartbeat. Never dials USSD. */
    fun snapshot(): KubeletReport

    /**
     * Reconcile airtime with the SIM only when the cached value is stale,
     * or [force] is true (manual check-balance command).
     * @return true if a USSD refresh ran and succeeded.
     */
    suspend fun reconcileAirtime(force: Boolean = false): Boolean
}
