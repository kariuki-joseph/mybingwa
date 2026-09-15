package com.onebingwa.app.devices.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceTest {

    @Test
    fun `create rejects blank identity`() {
        val error = runCatching {
            Device.create(id = " ", slug = "otter-7k", displayName = "Cedar")
        }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
        assertEquals("Device requires an id", error?.message)
    }

    @Test
    fun `create trims identity fields`() {
        val device = Device.create(id = " 1 ", slug = " otter-7k ", displayName = " Cedar ")

        assertEquals("1", device.id)
        assertEquals("otter-7k", device.slug)
        assertEquals("Cedar", device.displayName)
    }

    @Test
    fun `reconstitute loads imperfect stored identity`() {
        val device = Device.reconstitute(id = "", slug = "legacy", displayName = "")

        assertEquals("", device.id)
        assertEquals("legacy", device.slug)
        assertEquals("", device.displayName)
    }

    @Test
    fun `rename enforces non-blank name`() {
        val device = Device.create(id = "1", slug = "otter-7k", displayName = "Cedar")

        assertEquals("Cedar Till", device.rename(" Cedar Till ").displayName)
        val error = runCatching { device.rename("  ") }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
    }
}
