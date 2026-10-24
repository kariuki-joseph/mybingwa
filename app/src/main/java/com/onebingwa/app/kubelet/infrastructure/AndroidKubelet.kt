package com.onebingwa.app.kubelet.infrastructure

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.onebingwa.app.airtime.domain.AirtimeWallet
import com.onebingwa.app.applifecycle.domain.interfaces.AppControl
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.kubelet.application.ports.outbound.NodeCapabilityPort
import com.onebingwa.app.kubelet.domain.AirtimeBalanceDiff
import com.onebingwa.app.kubelet.domain.DeviceReport
import com.onebingwa.app.kubelet.domain.Kubelet
import com.onebingwa.app.kubelet.domain.NodeReport
import com.onebingwa.app.kubelet.domain.RunningState
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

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

    override fun deviceSnapshot(): DeviceReport {
        val memberships = workerCredentials.memberships()
        val airtimeBalance = when {
            !memberships.requiresUssdDial() -> 0.0
            airtimeDiff.mayReportBalance() -> airtimeWallet.snapshotAmount()
            else -> null
        }
        return DeviceReport(
            batteryLevel = batteryLevel(),
            runningState = RunningState.fromAppState(appControl.appState.value),
            airtimeBalance = airtimeBalance,
        )
    }

    override fun nodeSnapshots(): List<NodeReport> {
        val running = appControl.appState.value == AppState.STATE_RUNNING
        val queued = ongoingTransactions.snapshotQueued()
        val inFlightNamespaces = ongoingTransactions.inFlightNamespaces()
        val canRunUssd = nodeCapabilities.canRunUssd()
        val canSendMessages = nodeCapabilities.canSendMessages()

        return workerCredentials.memberships().toList()
            .filterNot { it.isConnect() }
            .map { membership ->
                val clusterId = membership.namespace
                val queuedForCluster = queued.count { it.namespace == clusterId }
                val busy = running && (
                    queuedForCluster > 0 || clusterId in inFlightNamespaces
                )
                NodeReport(
                    clusterId = clusterId,
                    busy = busy,
                    capabilities = membership.effectiveCapabilities(
                        canRunUssd = canRunUssd,
                        canSendMessages = canSendMessages,
                    ),
                    queuedTransactions = queuedForCluster.toDouble(),
                )
            }
    }

    override fun invalidateAirtime() {
        airtimeDiff.invalidate()
    }

    override suspend fun reconcileAirtime(): Boolean {
        if (!airtimeDiff.isInvalidated()) {
            return false
        }

        if (!reconciling.compareAndSet(false, true)) {
            return false
        }

        return try {
            if (!workerCredentials.memberships().mayQueryAirtime()) {
                airtimeDiff.markSynced()
                return false
            }
            if (!airtimeWallet.refresh()) {
                error("Airtime refresh did not complete")
            }
            airtimeDiff.markSynced()
            true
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
