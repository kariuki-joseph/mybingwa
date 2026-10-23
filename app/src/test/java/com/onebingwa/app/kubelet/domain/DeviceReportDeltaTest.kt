package com.onebingwa.app.kubelet.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceReportDeltaTest {

    @Test
    fun `first snapshot should post and repeats should not until a delta`() {
        val delta = DeviceReportDelta()
        val baseline = DeviceReport(
            batteryLevel = 81.0,
            runningState = RunningState.RUNNING,
            airtimeBalance = 12.5,
        )
        val same = DeviceReport(
            batteryLevel = 81.0,
            runningState = RunningState.RUNNING,
            airtimeBalance = 12.5,
        )
        val changed = DeviceReport(
            batteryLevel = 70.0,
            runningState = RunningState.RUNNING,
            airtimeBalance = 12.5,
        )

        assertTrue(delta.shouldPost(baseline))
        delta.markPosted(baseline)
        assertFalse(delta.shouldPost(same))
        assertTrue(delta.shouldPost(changed))
    }

    @Test
    fun `running state change is a delta`() {
        val delta = DeviceReportDelta()
        val running = DeviceReport(
            batteryLevel = 81.0,
            runningState = RunningState.RUNNING,
        )
        delta.markPosted(running)
        assertTrue(
            delta.shouldPost(
                DeviceReport(
                    batteryLevel = 81.0,
                    runningState = RunningState.PAUSED,
                ),
            ),
        )
    }

    @Test
    fun `reset restores the start baseline`() {
        val delta = DeviceReportDelta()
        val snapshot = DeviceReport(
            batteryLevel = 81.0,
            runningState = RunningState.RUNNING,
            airtimeBalance = 12.5,
        )
        delta.markPosted(snapshot)
        delta.reset()
        assertTrue(delta.shouldPost(snapshot))
    }
}
