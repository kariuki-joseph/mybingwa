package com.onebingwa.app.offers.infrastructure.reconcile

import android.util.Log
import com.onebingwa.app.offers.application.service.ClusterOffersReconciler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "ClusterOffersReconcile"
private const val INTERVAL_MS = 2 * 60 * 1000L

@Singleton
class ClusterOffersReconcileLoop @Inject constructor(
    private val reconciler: ClusterOffersReconciler,
) {
    fun start(scope: CoroutineScope): Job = scope.launch {
        while (isActive) {
            try {
                reconciler.execute()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Cluster offers reconcile failed", e)
            }
            delay(INTERVAL_MS)
        }
    }
}
