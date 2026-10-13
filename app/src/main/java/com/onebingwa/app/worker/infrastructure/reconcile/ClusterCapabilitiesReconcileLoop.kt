package com.onebingwa.app.worker.infrastructure.reconcile

import android.util.Log
import com.onebingwa.app.worker.application.service.ClusterCapabilitiesReconciler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "ClusterCapabilitiesReconcile"
private const val INTERVAL_MS = 2 * 60 * 1000L

@Singleton
class ClusterCapabilitiesReconcileLoop @Inject constructor(
    private val reconciler: ClusterCapabilitiesReconciler,
) {
    fun start(scope: CoroutineScope): Job = scope.launch {
        while (isActive) {
            try {
                reconciler.execute()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Cluster capabilities reconcile failed", e)
            }
            delay(INTERVAL_MS)
        }
    }
}
