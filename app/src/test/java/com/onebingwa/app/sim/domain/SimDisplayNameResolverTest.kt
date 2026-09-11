package com.onebingwa.app.sim.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SimDisplayNameResolverTest {

    @Test
    fun `uses custom name from phone settings`() {
        val name = SimDisplayNameResolver.resolve(
            slot = 2,
            displayName = "Safaricom Agent",
            carrierName = "Safaricom",
        )

        assertEquals("Safaricom Agent", name)
    }

    @Test
    fun `keeps display name even when it looks like a generic slot label`() {
        val name = SimDisplayNameResolver.resolve(
            slot = 2,
            displayName = "SIM 2",
            carrierName = "Safaricom",
        )

        assertEquals("SIM 2", name)
    }

    @Test
    fun `falls back to SIM slot when name and carrier are blank`() {
        val name = SimDisplayNameResolver.resolve(
            slot = 1,
            displayName = "  ",
            carrierName = null,
        )

        assertEquals("SIM 1", name)
    }

    @Test
    fun `falls back to carrier when display name is blank`() {
        val name = SimDisplayNameResolver.resolve(
            slot = 2,
            displayName = "  ",
            carrierName = "Safaricom",
        )

        assertEquals("Safaricom", name)
    }
}

class AvailableSimTest {

    @Test
    fun `omits subtitle when title is already the slot label`() {
        val sim = AvailableSim(slot = 2, subscriptionId = 7, displayName = "SIM 2")

        assertEquals("SIM 2", sim.slotLabel)
        assertNull(sim.subtitle)
    }

    @Test
    fun `shows slot as subtitle when the SIM was renamed`() {
        val sim = AvailableSim(slot = 2, subscriptionId = 7, displayName = "Work line")

        assertEquals("SIM 2", sim.subtitle)
    }
}
