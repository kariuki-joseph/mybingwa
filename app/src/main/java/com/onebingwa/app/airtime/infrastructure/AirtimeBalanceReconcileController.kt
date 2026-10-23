package com.onebingwa.app.airtime.infrastructure

import android.util.Log
import com.onebingwa.app.centrifugo.application.ports.inbound.CentrifugoPort
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.kubelet.domain.Kubelet
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "AirtimeBalanceReconcile"
private const val INTERVAL_MS = 2_000L
private const val MAX_BACKOFF_MS = 10 * 60 * 1000L

@Singleton
class AirtimeBalanceReconcileController @Inject constructor(
    private val kubelet: Kubelet,
    private val workerCredentials: WorkerCredentialPort,
    private val centrifugo: CentrifugoPort,
) {
    fun start(scope: CoroutineScope): Job = scope.launch {
        var retryDelayMs = INTERVAL_MS
        while (isActive) {
            val outcome = try {
                tick()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Airtime reconcile failed; retrying in ${retryDelayMs}ms", e)
                Tick.Failed
            }
            when (outcome) {
                Tick.Failed -> {
                    delay(retryDelayMs)
                    retryDelayMs = (retryDelayMs * 2).coerceAtMost(MAX_BACKOFF_MS)
                }
                Tick.Refreshed -> {
                    retryDelayMs = INTERVAL_MS
                    delay(INTERVAL_MS)
                }
                Tick.Idle -> delay(INTERVAL_MS)
                Tick.Skipped -> delay(retryDelayMs)
            }
        }
    }

    private suspend fun tick(): Tick {
        if (centrifugo.connectionState.value != ConnectionState.CONNECTED) return Tick.Skipped
        if (!workerCredentials.hasWorkerCredential()) return Tick.Skipped
        return if (kubelet.reconcileAirtime()) Tick.Refreshed else Tick.Idle
    }

    private enum class Tick {
        Refreshed,
        Idle,
        Skipped,
        Failed,
    }
}
