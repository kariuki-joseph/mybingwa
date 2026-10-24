package com.onebingwa.app.kubelet.infrastructure

import android.util.Log
import com.onebingwa.app.centrifugo.application.ports.inbound.CentrifugoPort
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.kubelet.application.ports.outbound.KubeletReportPort
import com.onebingwa.app.kubelet.domain.DeviceReportDelta
import com.onebingwa.app.kubelet.domain.Kubelet
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "DeviceReportController"
private const val SAMPLE_MS = 2_000L
private const val KEEP_ALIVE_MS = 40_000L

@Singleton
class DeviceReportController @Inject constructor(
    private val kubelet: Kubelet,
    private val delta: DeviceReportDelta,
    private val reports: KubeletReportPort,
    private val workerCredentials: WorkerCredentialPort,
    private val centrifugo: CentrifugoPort,
) {
    fun start(scope: CoroutineScope): Job {
        delta.reset()
        val lastLeaseAt = AtomicLong(0L)
        return scope.launch {
            while (isActive) {
                try {
                    tick(lastLeaseAt)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Device report tick failed", e)
                }
                delay(SAMPLE_MS)
            }
        }
    }

    private suspend fun tick(lastLeaseAt: AtomicLong) {
        if (centrifugo.connectionState.value != ConnectionState.CONNECTED) return
        if (!workerCredentials.hasWorkerCredential()) return

        val snapshot = kubelet.deviceSnapshot()
        val now = System.currentTimeMillis()
        val keepAliveDue = lastLeaseAt.get() == 0L ||
            now - lastLeaseAt.get() >= KEEP_ALIVE_MS

        when {
            delta.shouldPost(snapshot) -> {
                reports.reportDevice(snapshot)
                delta.markPosted(snapshot)
                lastLeaseAt.set(System.currentTimeMillis())
            }
            keepAliveDue -> {
                reports.renewPresenceLease()
                lastLeaseAt.set(System.currentTimeMillis())
            }
        }
    }
}
