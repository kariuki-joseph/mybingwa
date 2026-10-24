package com.onebingwa.app.centrifugo.domain.model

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
        assertEquals("device:otter-7k", CentrifugoChannel.device("otter-7k"))
        assertEquals("device:otter-7k", CentrifugoChannel.device("OTTER-7K"))
        assertEquals(
            "device:e381a15e-4ac1-44a4-990c-cd6a87648538",
            CentrifugoChannel.device("e381a15e-4ac1-44a4-990c-cd6a87648538"),
        )
        assertEquals(
            "notifications:user-abc",
            CentrifugoChannel.notifications("User-ABC"),
        )
        assertEquals("public", CentrifugoChannel.public())
    }
}
