package com.onebingwa.app.kubelet.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceReportTest {

    @Test
    fun `first snapshot is a delta`() {
        assertTrue(report().isDelta(null))
    }

    @Test
    fun `unchanged snapshot is not a delta`() {
        assertFalse(report().isDelta(report()))
    }

    @Test
    fun `airtime amount change is a delta`() {
        val previous = report(airtime = 12.5)
        assertTrue(report(airtime = 8.0).isDelta(previous))
        assertFalse(report(airtime = 12.5).isDelta(previous))
    }

    @Test
    fun `omitting airtime is not a delta but a new reportable amount is`() {
        val previous = report(airtime = 12.5)
        val omitted = DeviceReport(
            batteryLevel = 81.0,
            runningState = RunningState.RUNNING,
            airtimeBalance = null,
        )
        assertFalse(omitted.isDelta(previous))
        assertTrue(report(airtime = 8.0).isDelta(omitted))
    }

    @Test
    fun `battery integer percent change is a delta and fractional wiggle is not`() {
        val previous = report(battery = 81.2)
        assertFalse(report(battery = 81.4).isDelta(previous))
        assertTrue(report(battery = 82.0).isDelta(previous))
    }

    @Test
    fun `running state change is a delta`() {
        val previous = report(running = RunningState.RUNNING)
        assertTrue(report(running = RunningState.PAUSED).isDelta(previous))
        assertFalse(report(running = RunningState.RUNNING).isDelta(previous))
    }

    private fun report(
        airtime: Double = 12.5,
        battery: Double = 81.0,
        running: RunningState = RunningState.RUNNING,
    ) = DeviceReport(
        batteryLevel = battery,
        runningState = running,
        airtimeBalance = airtime,
    )
}

class NodeReportTest {

    @Test
    fun `busy edge is a delta and staying busy is not`() {
        val idle = report(busy = false)
        val busy = report(busy = true)
        assertTrue(busy.isDelta(idle))
        assertFalse(report(busy = true).isDelta(busy))
    }

    @Test
    fun `effective capabilities change is a delta`() {
        val previous = report(capabilities = listOf("run_ussd"))
        assertTrue(
            report(capabilities = listOf("run_ussd", "send_messages")).isDelta(previous),
        )
        assertTrue(report(capabilities = emptyList()).isDelta(previous))
        assertFalse(report(capabilities = listOf("run_ussd")).isDelta(previous))
    }

    @Test
    fun `queued transactions alone are not a delta`() {
        assertFalse(report(queued = 3.0).isDelta(report(queued = 0.0)))
    }

    private fun report(
        busy: Boolean = false,
        capabilities: List<String> = listOf("run_ussd"),
        queued: Double = 0.0,
    ) = NodeReport(
        clusterId = "cluster-a",
        busy = busy,
        capabilities = capabilities,
        queuedTransactions = queued,
    )
}
