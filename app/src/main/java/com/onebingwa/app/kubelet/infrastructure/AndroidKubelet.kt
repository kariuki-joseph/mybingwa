package com.onebingwa.app.kubelet.infrastructure

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.util.Log
import com.onebingwa.app.airtime.domain.AirtimeWallet
import com.onebingwa.app.applifecycle.domain.interfaces.AppControl
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.kubelet.domain.AirtimeBalanceDiff
import com.onebingwa.app.kubelet.domain.Kubelet
import com.onebingwa.app.kubelet.domain.KubeletReport
import com.onebingwa.app.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "Kubelet"

@Singleton
class AndroidKubelet @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val appControl: AppControl,
    private val ongoingTransactions: OngoingTransactionsRepository,
    private val workerCredentials: WorkerCredentialPort,
    private val airtimeWallet: AirtimeWallet,
    private val airtimeDiff: AirtimeBalanceDiff,
) : Kubelet {

    private val reconciling = AtomicBoolean(false)

    override fun snapshot(): KubeletReport {
        val queued = ongoingTransactions.snapshotQueued().size

        val busy = appControl.appState.value == AppState.STATE_RUNNING &&
                (ongoingTransactions.all().isNotEmpty() || queued > 0)

        val metrics = linkedMapOf(
            KubeletReport.METRIC_QUEUED_TRANSACTIONS to queued.toDouble(),
            KubeletReport.METRIC_AIRTIME_BALANCE to airtimeWallet.snapshotAmount(),
            KubeletReport.METRIC_BATTERY_LEVEL to batteryLevel(),
        )

        return KubeletReport(
            busy = busy,
            capabilities = workerCredentials.memberships().publishedCapabilities(),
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
        return ((level * 100.0) / scale).coerceIn(0.0, 100.0)
    }
}
