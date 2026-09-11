package com.onebingwa.app.devices.infrastructure.mapper

import com.google.gson.Gson
import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.domain.model.DeviceId
import com.onebingwa.app.devices.infrastructure.dto.CachedDeviceDto
import com.onebingwa.app.devices.infrastructure.dto.DeviceDto
import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceMappersTest {

    @Test
    fun `maps api dto identity fields`() {
        val device = DeviceDto(
            id = "1",
            deviceId = "otter-7k",
            name = "Cedar",
        ).toDomain()

        assertEquals("1", device.id)
        assertEquals(DeviceId.parse("otter-7k"), device.deviceId)
        assertEquals("Cedar", device.name)
    }

    @Test
    fun `round-trips identity through the local cache dto`() {
        val device = Device(
            id = "1",
            deviceId = DeviceId.parse("otter-7k"),
            name = "Cedar",
        )

        val cached = device.toCachedDto()
        val restored = cached.toDomain()

        assertEquals(device, restored)
        assertEquals("otter-7k", cached.deviceId)
    }

    @Test
    fun `gson cache json stores identity only`() {
        val gson = Gson()
        val json = gson.toJson(
            Device(
                id = "1",
                deviceId = DeviceId.parse("otter-7k"),
                name = "Cedar",
            ).toCachedDto(),
        )

        val cached = gson.fromJson(json, CachedDeviceDto::class.java)

        assertEquals("1", cached.id)
        assertEquals("otter-7k", cached.deviceId)
        assertEquals("Cedar", cached.name)
    }

    @Test
    fun `legacy cache json with presence fields still maps identity`() {
        val json = """
            {"id":"1","device_id":"otter-7k","name":"Cedar","is_online":true,
             "last_seen":"2026-08-20T12:00:00Z","online_until":"2026-08-20T12:05:00Z"}
        """.trimIndent()

        val device = Gson().fromJson(json, DeviceDto::class.java).toDomain()

        assertEquals("1", device.id)
        assertEquals(DeviceId.parse("otter-7k"), device.deviceId)
        assertEquals("Cedar", device.name)
    }
}
