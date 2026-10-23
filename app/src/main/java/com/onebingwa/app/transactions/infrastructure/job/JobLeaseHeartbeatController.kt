package com.onebingwa.app.transactions.infrastructure.job

import android.util.Log
import com.onebingwa.app.outbox.application.ports.outbound.OutboxPort
import com.onebingwa.app.outbox.infrastructure.relay.OutboxLateReporter
import com.onebingwa.app.transactions.application.ports.outbound.ActiveJobLeasePort
import com.onebingwa.app.transactions.application.ports.outbound.LostLeaseAbandonPort
import com.onebingwa.app.transactions.application.ports.outbound.StaleAssignmentException
import com.onebingwa.app.transactions.infrastructure.adapters.outbound.ActiveJobLeaseAdapter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "JobLeaseHeartbeat"
private const val MIN_INTERVAL_MS = 1_000L

@Singleton
class JobLeaseHeartbeatController @Inject constructor(
    private val activeJobLease: ActiveJobLeasePort,
    private val abandonLostLease: LostLeaseAbandonPort,
    private val outbox: OutboxPort,
    private val lateReporter: OutboxLateReporter,
) {
    fun start(scope: CoroutineScope): Job = scope.launch {
        while (isActive) {
            val job = activeJobLease.active
            if (job == null) {
                delay(MIN_INTERVAL_MS)
                continue
            }
            val interval = when (activeJobLease) {
                is ActiveJobLeaseAdapter -> activeJobLease.renewIntervalMs()
                else -> (job.leaseTtlSeconds.coerceAtLeast(3) * 1000L) / 3L
            }.coerceAtLeast(MIN_INTERVAL_MS)

            delay(interval)

            val current = activeJobLease.active ?: continue
            if (activeJobLease is ActiveJobLeaseAdapter && activeJobLease.isLocallyExpired()) {
                Log.w(TAG, "Local lease self-fence expired commandId=${current.commandId}")
                onLeaseLost(current.commandId)
                continue
            }
            try {
                activeJobLease.renewActive()
            } catch (e: CancellationException) {
                throw e
            } catch (e: StaleAssignmentException) {
                Log.w(TAG, "Lease renew conflict commandId=${e.commandId}")
                onLeaseLost(e.commandId)
            } catch (e: Exception) {
                Log.w(TAG, "Lease renew failed", e)
            }
        }
    }

    private suspend fun onLeaseLost(commandId: String) {
        outbox.rejectAllPending(commandId, LostLeaseAbandonPort.MESSAGE)
        lateReporter.reportRejected(commandId)
        abandonLostLease.abandon(commandId)
    }
}
