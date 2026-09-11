package com.onebingwa.app.devices.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceIdTest {

    @Test
    fun `trims and lowercases a valid id`() {
        val id = DeviceId.parse("  OTTER-7K  ")

        assertEquals("otter-7k", id.toString())
        assertEquals(DeviceId.parse("otter-7k"), id)
    }

    @Test
    fun `builds a device channel from the canonical lowercase id`() {
        val id = DeviceId.parse("OTTER-7K")

        assertEquals("otter-7k", id.value)
        assertEquals("device:otter-7k", id.toChannel())
        assertEquals("device:dev-01", DeviceId.parse("DEV-01").toChannel())
    }

    @Test
    fun `equality is by canonical value`() {
        assertEquals(DeviceId.parse("otter-7k"), DeviceId.parse("OTTER-7K"))
        assertNotEquals(DeviceId.parse("OTTER-7K"), DeviceId.parse("DEV-01"))
        assertTrue(DeviceId.parse("OTTER-7K").hashCode() == DeviceId.parse("otter-7k").hashCode())
    }

    @Test
    fun `does not re-apply server crockford rules`() {
        assertEquals("device-1", DeviceId.parse("device-1").value)
        assertEquals("otter-i1", DeviceId.parse("OTTER-I1").value)
    }

    @Test(expected = InvalidDeviceIdException::class)
    fun `rejects a blank id`() {
        DeviceId.parse("  ")
    }
}
