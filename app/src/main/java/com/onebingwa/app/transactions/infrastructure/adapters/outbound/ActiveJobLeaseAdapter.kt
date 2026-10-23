package com.onebingwa.app.transactions.infrastructure.adapters.outbound

import android.os.SystemClock
import android.util.Log
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.data.remote.api.mapper.toApiError
import com.onebingwa.app.transactions.application.ports.outbound.ActiveJobLeasePort
import com.onebingwa.app.transactions.application.ports.outbound.StaleAssignmentException
import com.onebingwa.app.transactions.domain.model.JobLease
import com.onebingwa.app.worker.infrastructure.dto.RenewLeaseRequest
import com.onebingwa.app.worker.infrastructure.dto.RenewLeaseResponse
import kotlinx.coroutines.delay
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "ActiveJobLease"
private const val RETRY_BACKOFF_MS = 200L

@Singleton
class ActiveJobLeaseAdapter @Inject constructor(
    private val api: ApiService,
) : ActiveJobLeasePort {
    @Volatile
    override var active: JobLease? = null
        private set

    private val nodeAttempts = AtomicInteger(0)
    private val leaseDeadlineElapsed = AtomicLong(0L)

    override fun currentNodeAttempts(): Int = nodeAttempts.get()

    override fun replaceActive(lease: JobLease?) {
        active = lease
        nodeAttempts.set(if (lease == null) 0 else 1)
        if (lease == null) {
            leaseDeadlineElapsed.set(0L)
        } else {
            armDeadlineFromSentAt(SystemClock.elapsedRealtime(), lease.leaseTtlSeconds)
        }
    }

    override fun bindLocalTransaction(transactionId: UUID) {
        val current = active ?: return
        active = current.bind(transactionId)
    }

    override fun leaseFor(transactionId: UUID): JobLease? =
        active?.takeIf { it.localTransactionId == transactionId }

    override suspend fun renewActive() {
        renewOnce()
    }

    override suspend fun renewForCheckout(waitBudgetMs: Long) {
        val deadline = SystemClock.elapsedRealtime() + waitBudgetMs.coerceAtLeast(1L)
        var attempt = 0
        while (true) {
            try {
                renewOnce()
                return
            } catch (e: StaleAssignmentException) {
                throw e
            } catch (e: Exception) {
                attempt += 1
                val now = SystemClock.elapsedRealtime()
                if (now >= deadline) {
                    Log.w(TAG, "Checkout renew exhausted waitBudgetMs=$waitBudgetMs attempts=$attempt", e)
                    throw e
                }
                val sleep = RETRY_BACKOFF_MS.coerceAtMost(deadline - now)
                delay(sleep)
            }
        }
    }

    override fun remainingLeaseMs(): Long {
        val deadline = leaseDeadlineElapsed.get()
        if (deadline <= 0L) return 0L
        return (deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
    }

    private suspend fun renewOnce() {
        val lease = active ?: return
        val commandId = lease.commandId.trim()
        if (commandId.isEmpty()) return

        val sentAt = SystemClock.elapsedRealtime()
        val response = api.renewCommandLease(commandId, RenewLeaseRequest(lease.fencingToken))
        when {
            response.code() == 409 || response.code() == 410 -> {
                clearActive()
                throw StaleAssignmentException(commandId = commandId, httpCode = response.code())
            }
            !response.isSuccessful -> {
                val message = response.errorBody()?.toApiError()?.message ?: "Failed to renew lease"
                throw Exception(message)
            }
            else -> {
                val body: RenewLeaseResponse? = response.body()?.data
                val ttl = body?.leaseTtlSeconds ?: lease.leaseTtlSeconds
                if (body?.leaseTtlSeconds != null && body.leaseTtlSeconds > 0) {
                    active = lease.withTtl(body.leaseTtlSeconds)
                }
                armDeadlineFromSentAt(sentAt, ttl)
            }
        }
    }

    override fun clearActive() {
        active = null
        nodeAttempts.set(0)
        leaseDeadlineElapsed.set(0L)
    }

    fun isLocallyExpired(): Boolean {
        val deadline = leaseDeadlineElapsed.get()
        return deadline > 0L && SystemClock.elapsedRealtime() >= deadline
    }

    fun renewIntervalMs(): Long {
        val ttl = (active?.leaseTtlSeconds ?: 40).coerceAtLeast(3)
        return (ttl * 1000L) / 3L
    }

    private fun armDeadlineFromSentAt(sentAtElapsed: Long, leaseTtlSeconds: Int) {
        val ttlMs = leaseTtlSeconds.coerceAtLeast(1) * 1000L
        val candidate = sentAtElapsed + ttlMs
        while (true) {
            val current = leaseDeadlineElapsed.get()
            val next = maxOf(current, candidate)
            if (leaseDeadlineElapsed.compareAndSet(current, next)) return
        }
    }
}
