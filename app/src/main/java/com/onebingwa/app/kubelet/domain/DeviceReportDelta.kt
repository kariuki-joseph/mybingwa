package com.onebingwa.app.kubelet.domain

import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceReportDelta @Inject constructor() {
    private val lastPosted = AtomicReference<DeviceReport?>(null)

    fun shouldPost(snapshot: DeviceReport): Boolean =
        snapshot.isDelta(lastPosted.get())

    fun markPosted(snapshot: DeviceReport) {
        lastPosted.set(snapshot)
    }

    fun reset() {
        lastPosted.set(null)
    }
}
