package com.onebingwa.app.kubelet.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KubeletHeartbeatDeltaTest {

    @Test
    fun `first snapshot should post and repeats should not until a delta`() {
        val delta = KubeletHeartbeatDelta()
        val baseline = report(busy = false)
        val stillIdle = report(busy = false)
        val busy = report(busy = true)

        assertTrue(delta.shouldPost(baseline))
        delta.markPosted(baseline)
        assertFalse(delta.shouldPost(stillIdle))
        assertTrue(delta.shouldPost(busy))
    }

    @Test
    fun `failed post is retried because last posted is unchanged`() {
        val delta = KubeletHeartbeatDelta()
        val snapshot = report()

        assertTrue(delta.shouldPost(snapshot))
        assertTrue(delta.shouldPost(snapshot))
        delta.markPosted(snapshot)
        assertFalse(delta.shouldPost(snapshot))
    }

    @Test
    fun `reset restores the start baseline`() {
        val delta = KubeletHeartbeatDelta()
        val snapshot = report()
        delta.markPosted(snapshot)

        delta.reset()

        assertTrue(delta.shouldPost(snapshot))
    }

    private fun report(
        busy: Boolean = false,
        capabilities: List<String> = listOf("run_ussd"),
    ) = KubeletReport(
        busy = busy,
        capabilities = capabilities,
        metrics = mapOf(
            KubeletReport.METRIC_QUEUED_TRANSACTIONS to 0.0,
            KubeletReport.METRIC_AIRTIME_BALANCE to 12.5,
            KubeletReport.METRIC_BATTERY_LEVEL to 81.0,
        ),
    )
}
