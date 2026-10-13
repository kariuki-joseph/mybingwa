package com.onebingwa.app.transactions.infrastructure.work

import android.util.Log
import com.onebingwa.app.transactions.application.service.FetchAssignedWork
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "LeaseRenewal"
private const val INTERVAL_MS = 20_000L

@Singleton
class LeaseRenewalController @Inject constructor(
    private val fetchAssignedWork: FetchAssignedWork,
) {
    fun start(scope: CoroutineScope): Job = scope.launch {
        while (isActive) {
            delay(INTERVAL_MS)
            if (fetchAssignedWork.active == null) continue
            try {
                fetchAssignedWork.renewActive()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Lease renew failed", e)
            }
        }
    }
}
