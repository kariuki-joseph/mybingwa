package com.onebingwa.app.kubelet.infrastructure

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.util.Log
import com.onebingwa.app.airtime.domain.AirtimeWallet
import com.onebingwa.app.applifecycle.domain.interfaces.AppControl
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.kubelet.application.ports.outbound.NodeCapabilityPort
import com.onebingwa.app.kubelet.domain.AirtimeBalanceDiff
import com.onebingwa.app.kubelet.domain.Kubelet
import com.onebingwa.app.kubelet.domain.KubeletReport
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

private const val TAG = "Kubelet"

@Singleton
class AndroidKubelet @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val appControl: AppControl,
    private val ongoingTransactions: OngoingTransactionsRepository,
    private val workerCredentials: WorkerCredentialPort,
    private val airtimeWallet: AirtimeWallet,
    private val airtimeDiff: AirtimeBalanceDiff,
    private val nodeCapabilities: NodeCapabilityPort,
) : Kubelet {

    private val reconciling = AtomicBoolean(false)

    override fun snapshot(): KubeletReport {
        val queued = ongoingTransactions.snapshotQueued().size

        val busy = appControl.appState.value == AppState.STATE_RUNNING &&
                (ongoingTransactions.all().isNotEmpty() || queued > 0)

        val memberships = workerCredentials.memberships()
        val metrics = linkedMapOf(
            KubeletReport.METRIC_QUEUED_TRANSACTIONS to queued.toDouble(),
            KubeletReport.METRIC_BATTERY_LEVEL to batteryLevel(),
        )
        // Only publish airtime after a successful dial + parse (or 0 when USSD
        // is not required). Never ship a cached wallet value as if it were fresh.
        when {
            !memberships.requiresUssdDial() ->
                metrics[KubeletReport.METRIC_AIRTIME_BALANCE] = 0.0
            airtimeDiff.mayReportBalance() ->
                metrics[KubeletReport.METRIC_AIRTIME_BALANCE] = airtimeWallet.snapshotAmount()
        }

        return KubeletReport(
            busy = busy,
            capabilities = memberships.effectiveCapabilities(
                canRunUssd = nodeCapabilities.canRunUssd(),
                canSendMessages = nodeCapabilities.canSendMessages(),
            ),
            metrics = metrics,
        )
    }

    override suspend fun reconcileAirtime(force: Boolean): Boolean {
        if (!force && !airtimeDiff.isInvalidated()) {
            return false
        }

        if (!reconciling.compareAndSet(false, true)) {
            return false
        }

        return try {
            if (!workerCredentials.memberships().mayQueryAirtime()) {
                // Nothing to dial; clear the startup invalidation so we do not spin.
                airtimeDiff.markSynced()
                return false
            }
            // Drop any previously reported balance for this check epoch so
            // heartbeats cannot publish the prior wallet value mid-dial.
            airtimeDiff.invalidate()
            val refreshed = airtimeWallet.refresh()
            if (refreshed) {
                airtimeDiff.markSynced()
            }
            refreshed
        } catch (e: Exception) {
            Log.w(TAG, "Airtime reconcile failed", e)
            false
        } finally {
            reconciling.set(false)
        }
    }

    private fun batteryLevel(): Double {
        val battery = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            ?: return 0.0
        val level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        if (level < 0) return 0.0
        return ((level * 100.0) / scale).roundToInt().coerceIn(0, 100).toDouble()
    }
}
