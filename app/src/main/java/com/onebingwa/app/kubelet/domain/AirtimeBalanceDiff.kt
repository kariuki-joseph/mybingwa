package com.onebingwa.app.kubelet.domain

import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AirtimeBalanceDiff @Inject constructor() {
    private val invalidated = AtomicBoolean(true)
    private val reportable = AtomicBoolean(false)

    fun invalidate() {
        invalidated.set(true)
        reportable.set(false)
    }

    fun isInvalidated(): Boolean = invalidated.get()

    fun mayReportBalance(): Boolean = reportable.get()

    fun markSynced() {
        invalidated.set(false)
        reportable.set(true)
    }
}
