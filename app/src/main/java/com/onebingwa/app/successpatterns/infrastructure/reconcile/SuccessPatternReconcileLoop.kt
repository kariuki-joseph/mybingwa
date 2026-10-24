package com.onebingwa.app.successpatterns.infrastructure.reconcile

import android.util.Log
import com.onebingwa.app.successpatterns.application.ports.inbound.ReconcileSuccessPatterns
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SuccessPatternReconcile"
private const val INTERVAL_MS = 2 * 60 * 1000L

@Singleton
class SuccessPatternReconcileLoop @Inject constructor(
    private val reconcile: ReconcileSuccessPatterns,
) {
    fun start(scope: CoroutineScope): Job = scope.launch {
        while (isActive) {
            try {
                reconcile.execute()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Success pattern reconcile failed", e)
            }
            delay(INTERVAL_MS)
        }
    }
}
