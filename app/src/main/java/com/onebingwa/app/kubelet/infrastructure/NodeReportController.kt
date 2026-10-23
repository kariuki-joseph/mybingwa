package com.onebingwa.app.kubelet.infrastructure

import android.util.Log
import com.onebingwa.app.centrifugo.application.ports.inbound.CentrifugoPort
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.kubelet.application.ports.outbound.KubeletReportPort
import com.onebingwa.app.kubelet.domain.Kubelet
import com.onebingwa.app.kubelet.domain.NodeReportDelta
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "NodeReportController"
private const val SAMPLE_MS = 2_000L

@Singleton
class NodeReportController @Inject constructor(
    private val kubelet: Kubelet,
    private val delta: NodeReportDelta,
    private val reports: KubeletReportPort,
    private val workerCredentials: WorkerCredentialPort,
    private val centrifugo: CentrifugoPort,
) {
    fun start(scope: CoroutineScope): Job {
        delta.reset()
        return scope.launch {
            while (isActive) {
                try {
                    tick()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Node report tick failed", e)
                }
                delay(SAMPLE_MS)
            }
        }
    }

    private suspend fun tick() {
        if (centrifugo.connectionState.value != ConnectionState.CONNECTED) return
        if (!workerCredentials.hasWorkerCredential()) return

        val snapshots = kubelet.nodeSnapshots()
        val changed = delta.changedSince(snapshots)
        if (changed.isEmpty()) return

        reports.reportNodes(changed)
        delta.syncPosted(snapshots)
    }
}
