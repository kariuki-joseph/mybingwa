package com.onebingwa.app.kubelet.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KubeletReportTest {

    @Test
    fun `first snapshot is a heartbeat delta`() {
        assertTrue(report().isHeartbeatDelta(null))
    }

    @Test
    fun `unchanged snapshot is not a delta`() {
        val previous = report()
        assertFalse(report().isHeartbeatDelta(previous))
    }

    @Test
    fun `busy edge is a delta and staying busy is not`() {
        val idle = report(busy = false)
        val busy = report(busy = true)
        assertTrue(busy.isHeartbeatDelta(idle))
        assertFalse(report(busy = true).isHeartbeatDelta(busy))
    }

    @Test
    fun `airtime amount change is a delta`() {
        val previous = report(airtime = 12.5)
        assertTrue(report(airtime = 8.0).isHeartbeatDelta(previous))
        assertFalse(report(airtime = 12.5).isHeartbeatDelta(previous))
    }

    @Test
    fun `omitting airtime is not a delta but a new reportable amount is`() {
        val previous = report(airtime = 12.5)
        val omitted = reportWithoutAirtime()
        assertFalse(omitted.isHeartbeatDelta(previous))
        assertTrue(report(airtime = 8.0).isHeartbeatDelta(omitted))
    }

    @Test
    fun `battery integer percent change is a delta and fractional wiggle is not`() {
        val previous = report(battery = 81.2)
        assertFalse(report(battery = 81.4).isHeartbeatDelta(previous))
        assertTrue(report(battery = 82.0).isHeartbeatDelta(previous))
    }

    @Test
    fun `effective capabilities change is a delta`() {
        val previous = report(capabilities = listOf("run_ussd"))
        assertTrue(
            report(capabilities = listOf("run_ussd", "send_messages"))
                .isHeartbeatDelta(previous),
        )
        assertTrue(report(capabilities = emptyList()).isHeartbeatDelta(previous))
        assertFalse(
            report(capabilities = listOf("run_ussd")).isHeartbeatDelta(previous),
        )
    }

    @Test
    fun `queued transactions alone are not a delta`() {
        val previous = report(queued = 0.0)
        assertFalse(report(queued = 3.0).isHeartbeatDelta(previous))
    }

    private fun report(
        busy: Boolean = false,
        capabilities: List<String> = listOf("run_ussd"),
        queued: Double = 0.0,
        airtime: Double = 12.5,
        battery: Double = 81.0,
    ) = KubeletReport(
        busy = busy,
        capabilities = capabilities,
        metrics = mapOf(
            KubeletReport.METRIC_QUEUED_TRANSACTIONS to queued,
            KubeletReport.METRIC_AIRTIME_BALANCE to airtime,
            KubeletReport.METRIC_BATTERY_LEVEL to battery,
        ),
    )

    private fun reportWithoutAirtime(
        busy: Boolean = false,
        capabilities: List<String> = listOf("run_ussd"),
        queued: Double = 0.0,
        battery: Double = 81.0,
    ) = KubeletReport(
        busy = busy,
        capabilities = capabilities,
        metrics = mapOf(
            KubeletReport.METRIC_QUEUED_TRANSACTIONS to queued,
            KubeletReport.METRIC_BATTERY_LEVEL to battery,
        ),
    )
}
