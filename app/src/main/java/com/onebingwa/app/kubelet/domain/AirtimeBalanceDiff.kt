package com.onebingwa.app.kubelet.domain

import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Kubernetes-style desired vs actual for airtime.
 * A real (non-balance-check) transaction run invalidates the cached balance.
 * The Kubelet reconciles only while this diff is invalidated, or when forced
 * by a check-balance command.
 *
 * Outbound heartbeats may include airtimeBalance only after a successful
 * USSD dial + parse ([markSynced]); until then the metric is omitted so a
 * stale wallet value is never published as if it were fresh.
 *
 * Starts invalidated so the first online cycle dials before the first report.
 */
@Singleton
class AirtimeBalanceDiff @Inject constructor() {
    private val invalidated = AtomicBoolean(true)
    private val reportable = AtomicBoolean(false)

    fun invalidate() {
        invalidated.set(true)
        reportable.set(false)
    }

    fun isInvalidated(): Boolean = invalidated.get()

    /** True only after a successful dial + parse for the current sync epoch. */
    fun mayReportBalance(): Boolean = reportable.get()

    fun markSynced() {
        invalidated.set(false)
        reportable.set(true)
    }
}
