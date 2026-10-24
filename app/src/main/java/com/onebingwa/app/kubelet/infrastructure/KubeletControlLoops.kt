package com.onebingwa.app.kubelet.infrastructure

import com.onebingwa.app.airtime.infrastructure.AirtimeBalanceCheckCleanupController
import com.onebingwa.app.airtime.infrastructure.AirtimeBalanceReconcileController
import com.onebingwa.app.offers.infrastructure.reconcile.ClusterOffersReconcileLoop
import com.onebingwa.app.successpatterns.infrastructure.reconcile.SuccessPatternReconcileLoop
import com.onebingwa.app.outbox.infrastructure.relay.OutboxRelayController
import com.onebingwa.app.transactions.infrastructure.job.JobLeaseHeartbeatController
import com.onebingwa.app.worker.infrastructure.reconcile.ClusterCapabilitiesReconcileLoop

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KubeletControlLoops @Inject constructor(
    private val successPatterns: SuccessPatternReconcileLoop,
    private val clusterOffers: ClusterOffersReconcileLoop,
    private val clusterCapabilities: ClusterCapabilitiesReconcileLoop,
    private val deviceReports: DeviceReportController,
    private val nodeReports: NodeReportController,
    private val airtimeBalanceReconcile: AirtimeBalanceReconcileController,
    private val airtimeBalanceCleanup: AirtimeBalanceCheckCleanupController,
    private val jobLeaseHeartbeat: JobLeaseHeartbeatController,
    private val outboxRelay: OutboxRelayController,
) {
    fun start(scope: CoroutineScope): Job {
        val children = listOf(
            successPatterns.start(scope),
            clusterOffers.start(scope),
            clusterCapabilities.start(scope),
            deviceReports.start(scope),
            nodeReports.start(scope),
            airtimeBalanceReconcile.start(scope),
            airtimeBalanceCleanup.start(scope),
            jobLeaseHeartbeat.start(scope),
            outboxRelay.start(scope),
        )
        return scope.launch {
            try {
                awaitCancellation()
            } finally {
                children.forEach { it.cancel() }
            }
        }
    }
}
