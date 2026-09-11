package com.onebingwa.app.kubelet.domain

import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Kubernetes-style desired vs actual for airtime.
 * A real (non-balance-check) transaction run invalidates the cached balance.
 * The Kubelet reconciles only while this diff is invalidated, or when forced
 * by a check-balance command.
 */
@Singleton
class AirtimeBalanceDiff @Inject constructor() {
    private val invalidated = AtomicBoolean(false)

    fun invalidate() {
        invalidated.set(true)
    }

    fun isInvalidated(): Boolean = invalidated.get()

    fun markSynced() {
        invalidated.set(false)
    }
}
