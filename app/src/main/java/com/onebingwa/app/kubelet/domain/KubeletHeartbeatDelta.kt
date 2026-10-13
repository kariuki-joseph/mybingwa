package com.onebingwa.app.kubelet.domain

import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Remembers the last successfully posted kubelet snapshot so the node only
 * reports when an affected parameter actually changed.
 */
@Singleton
class KubeletHeartbeatDelta @Inject constructor() {
    private val lastPosted = AtomicReference<KubeletReport?>(null)

    fun shouldPost(snapshot: KubeletReport): Boolean =
        snapshot.isHeartbeatDelta(lastPosted.get())

    fun markPosted(snapshot: KubeletReport) {
        lastPosted.set(snapshot)
    }

    fun reset() {
        lastPosted.set(null)
    }
}
