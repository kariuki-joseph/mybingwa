package com.onebingwa.app.centrifugo.domain.model

import com.onebingwa.app.devices.domain.model.DeviceId
import org.junit.Assert.assertEquals
import org.junit.Test

class CentrifugoChannelTest {

    @Test
    fun `normalizes mixed-case channels with Locale ROOT`() {
        assertEquals("device:otter-7k", CentrifugoChannel.normalize("device:OTTER-7K"))
        assertEquals("device:otter-7k", CentrifugoChannel.normalize("  Device:Otter-7K  "))
        assertEquals("public", CentrifugoChannel.normalize("Public"))
    }

    @Test
    fun `builds device and notification channels in lowercase`() {
        assertEquals("device:otter-7k", CentrifugoChannel.device(DeviceId.parse("OTTER-7K")))
        assertEquals(
            "notifications:user-abc",
            CentrifugoChannel.notifications("User-ABC"),
        )
        assertEquals("public", CentrifugoChannel.PUBLIC)
    }
}
