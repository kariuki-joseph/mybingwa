package com.onebingwa.app.kubelet.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NodeReportDeltaTest {

    @Test
    fun `posts only clusters whose observations changed`() {
        val delta = NodeReportDelta()
        val aIdle = node("a", busy = false)
        val bIdle = node("b", busy = false)
        delta.syncPosted(listOf(aIdle, bIdle))

        val aBusy = node("a", busy = true)
        val changed = delta.changedSince(listOf(aBusy, bIdle))

        assertEquals(listOf(aBusy), changed)
    }

    @Test
    fun `membership change posts the full set`() {
        val delta = NodeReportDelta()
        delta.syncPosted(listOf(node("a")))
        val next = listOf(node("a"), node("b"))
        assertEquals(next, delta.changedSince(next))
    }

    @Test
    fun `queued alone is not a delta`() {
        val delta = NodeReportDelta()
        val baseline = node("a", queued = 0.0)
        delta.syncPosted(listOf(baseline))
        assertTrue(delta.changedSince(listOf(node("a", queued = 3.0))).isEmpty())
    }

    private fun node(
        clusterId: String,
        busy: Boolean = false,
        capabilities: List<String> = listOf("run_ussd"),
        queued: Double = 0.0,
    ) = NodeReport(
        clusterId = clusterId,
        busy = busy,
        capabilities = capabilities,
        queuedTransactions = queued,
    )
}
