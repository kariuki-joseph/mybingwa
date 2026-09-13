package com.onebingwa.app.devices.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceTest {

    @Test
    fun `create rejects blank identity`() {
        val error = runCatching {
            Device.create(id = " ", deviceId = "otter-7k", name = "Cedar")
        }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
        assertEquals("Device requires an id", error?.message)
    }

    @Test
    fun `create trims identity fields`() {
        val device = Device.create(id = " 1 ", deviceId = " otter-7k ", name = " Cedar ")

        assertEquals("1", device.id)
        assertEquals("otter-7k", device.deviceId)
        assertEquals("Cedar", device.name)
    }

    @Test
    fun `reconstitute loads imperfect stored identity`() {
        val device = Device.reconstitute(id = "", deviceId = "legacy", name = "")

        assertEquals("", device.id)
        assertEquals("legacy", device.deviceId)
        assertEquals("", device.name)
    }

    @Test
    fun `rename enforces non-blank name`() {
        val device = Device.create(id = "1", deviceId = "otter-7k", name = "Cedar")

        assertEquals("Cedar Till", device.rename(" Cedar Till ").name)
        val error = runCatching { device.rename("  ") }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
    }
}
