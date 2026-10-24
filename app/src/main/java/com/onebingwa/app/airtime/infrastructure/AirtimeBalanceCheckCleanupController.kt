package com.onebingwa.app.airtime.infrastructure

import android.util.Log
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "AirtimeBalanceCleanup"
private const val MAX_AGE_MS = 60 * 60 * 1000L
private const val INTERVAL_MS = 60 * 60 * 1000L

@Singleton
class AirtimeBalanceCheckCleanupController @Inject constructor(
    private val transactions: TransactionRepository,
    private val ongoing: OngoingTransactionsRepository,
) {
    fun start(scope: CoroutineScope): Job = scope.launch {
        while (isActive) {
            try {
                cleanup()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Balance-check cleanup failed", e)
            }
            delay(INTERVAL_MS)
        }
    }

    private suspend fun cleanup() {
        val cutoff = System.currentTimeMillis() - MAX_AGE_MS
        val deleted = transactions.deleteByTypeOlderThan(
            type = TransactionType.AIRTIME_BALANCE_CHECK,
            before = cutoff,
        )
        deleted.forEach { ongoing.remove(it) }
        if (deleted.isNotEmpty()) {
            Log.i(TAG, "Removed ${deleted.size} stale airtime balance checks")
        }
    }
}
