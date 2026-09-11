package com.onebingwa.app.devices.infrastructure.mapper

import com.google.gson.Gson
import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.domain.model.DeviceId
import com.onebingwa.app.devices.infrastructure.dto.CachedDeviceDto
import com.onebingwa.app.devices.infrastructure.dto.DeviceDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class DeviceMappersTest {

    @Test
    fun `maps dto timestamps through toLocalTime`() {
        val lastSeen = Instant.parse("2026-08-20T12:00:00Z").toEpochMilli()
        val onlineUntil = Instant.parse("2026-08-20T12:05:00Z").toEpochMilli()

        val device = DeviceDto(
            id = "1",
            deviceId = "otter-7k",
            name = "Cedar",
            isOnline = true,
            lastSeen = "2026-08-20T12:00:00Z",
            onlineUntil = "2026-08-20T12:05:00Z",
        ).toDomain()

        assertEquals("1", device.id)
        assertEquals(DeviceId.parse("otter-7k"), device.deviceId)
        assertEquals("Cedar", device.name)
        assertEquals(true, device.isOnline)
        assertEquals(lastSeen, device.lastSeen)
        assertEquals(onlineUntil, device.onlineUntil)
    }

    @Test
    fun `maps missing timestamps to null`() {
        val device = DeviceDto(
            id = "1",
            deviceId = "otter-7k",
            name = "Cedar",
            isOnline = false,
        ).toDomain()

        assertNull(device.lastSeen)
        assertNull(device.onlineUntil)
    }

    @Test
    fun `round-trips epoch millis through the local cache dto`() {
        val lastSeen = Instant.parse("2026-08-20T12:00:00Z").toEpochMilli()
        val device = Device(
            id = "1",
            deviceId = DeviceId.parse("otter-7k"),
            name = "Cedar",
            isOnline = true,
            lastSeen = lastSeen,
            onlineUntil = lastSeen + 60_000L,
        )

        val cached = device.toCachedDto()
        val restored = cached.toDomain()

        assertEquals(device.lastSeen, restored.lastSeen)
        assertEquals(device.onlineUntil, restored.onlineUntil)
        assertEquals(lastSeen, cached.lastSeen)
        assertEquals(lastSeen + 60_000L, cached.onlineUntil)
    }

    @Test
    fun `gson cache json stores lastSeen as epoch millis`() {
        val lastSeen = Instant.parse("2026-08-20T12:00:00Z").toEpochMilli()
        val gson = Gson()
        val json = gson.toJson(
            Device(
                id = "1",
                deviceId = DeviceId.parse("otter-7k"),
                name = "Cedar",
                isOnline = true,
                lastSeen = lastSeen,
                onlineUntil = lastSeen + 60_000L,
            ).toCachedDto(),
        )

        val cached = gson.fromJson(json, CachedDeviceDto::class.java)

        assertEquals(lastSeen, cached.lastSeen)
        assertEquals(lastSeen + 60_000L, cached.onlineUntil)
    }

    @Test
    fun `legacy iso cache json still maps through DeviceDto`() {
        val lastSeen = Instant.parse("2026-08-20T12:00:00Z").toEpochMilli()
        val json = """
            {"id":"1","device_id":"otter-7k","name":"Cedar","is_online":true,
             "last_seen":"2026-08-20T12:00:00Z","online_until":"2026-08-20T12:05:00Z"}
        """.trimIndent()

        val device = Gson().fromJson(json, DeviceDto::class.java).toDomain()

        assertEquals(lastSeen, device.lastSeen)
        assertEquals(Instant.parse("2026-08-20T12:05:00Z").toEpochMilli(), device.onlineUntil)
    }
}
