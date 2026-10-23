package com.onebingwa.app.transactions.ussd.domain.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UssdScreenSessionMemoryTest {

    @Test
    fun remember_storesInputAndDetectsEcho() {
        val memory = UssdScreenSessionMemory()
        val menu = "1. Bundles\n2. Account"
        memory.remember(menu, "1")

        assertEquals("1", memory.inputFor(menu))
        assertTrue(memory.isEchoOfLastSubmit(menu, "1"))
        assertFalse(memory.isEchoOfLastSubmit(menu, "2"))
        assertFalse(memory.isEchoOfLastSubmit("other", "1"))
        assertTrue(memory.isAwaitingNextPage(menu))
        assertEquals("1", memory.lastInput())
    }

    @Test
    fun sameScreenDifferentInput_isNotEcho() {
        val memory = UssdScreenSessionMemory()
        memory.remember("menu", "1")

        // Later navigation step on identical text must not look like a post-Send echo.
        assertFalse(memory.isEchoOfLastSubmit("menu", "3"))
        assertEquals("1", memory.inputFor("menu"))
    }

    @Test
    fun afterLeavingScreen_priorFingerprintIsNotAwaiting() {
        val memory = UssdScreenSessionMemory()
        memory.remember("menu-a", "5")
        memory.remember("menu-b", "2")

        assertFalse(memory.isAwaitingNextPage("menu-a"))
        assertTrue(memory.isAwaitingNextPage("menu-b"))
        assertFalse(memory.isEchoOfLastSubmit("menu-a", "5"))
        assertTrue(memory.isEchoOfLastSubmit("menu-b", "2"))
        assertEquals("2", memory.lastInput())
        assertEquals("5", memory.inputFor("menu-a"))
    }

    @Test
    fun remember_overwritesPriorInputForSameFingerprint() {
        val memory = UssdScreenSessionMemory()
        memory.remember("menu", "1")
        memory.remember("other", "9")
        memory.remember("menu", "3")

        assertEquals("3", memory.inputFor("menu"))
        assertEquals("3", memory.lastInput())
        assertTrue(memory.isEchoOfLastSubmit("menu", "3"))
        assertFalse(memory.isEchoOfLastSubmit("menu", "1"))
    }

    @Test
    fun invalidRetry_allowsThreeThenExhausts() {
        val memory = UssdScreenSessionMemory()
        memory.remember("menu", "0712345678")

        assertEquals(1, memory.beginInvalidRetry())
        assertEquals(2, memory.beginInvalidRetry())
        assertEquals(3, memory.beginInvalidRetry())
        assertNull(memory.beginInvalidRetry())
        assertEquals(3, memory.invalidRetryCount())
    }

    @Test
    fun remember_alwaysResetsInvalidRetries() {
        val memory = UssdScreenSessionMemory()
        memory.remember("menu", "1")
        memory.beginInvalidRetry()
        memory.beginInvalidRetry()
        assertEquals(2, memory.invalidRetryCount())

        memory.remember("menu", "1")
        assertEquals(0, memory.invalidRetryCount())

        memory.beginInvalidRetry()
        memory.remember("next-menu", "2")
        assertEquals(0, memory.invalidRetryCount())
    }

    @Test
    fun markSubmitted_doesNotAddToSessionMap() {
        val memory = UssdScreenSessionMemory()
        memory.remember("menu", "1")
        memory.markSubmitted("Invalid input\nmenu", "1")

        assertNull(memory.inputFor("Invalid input\nmenu"))
        assertEquals("1", memory.inputFor("menu"))
        assertTrue(memory.isAwaitingNextPage("Invalid input\nmenu"))
        assertTrue(memory.isEchoOfLastSubmit("Invalid input\nmenu", "1"))
    }

    @Test
    fun clear_wipesMapAndRetryState() {
        val memory = UssdScreenSessionMemory()
        memory.remember("menu", "1")
        memory.beginInvalidRetry()
        memory.clear()

        assertNull(memory.inputFor("menu"))
        assertNull(memory.lastInput())
        assertEquals(0, memory.invalidRetryCount())
        assertFalse(memory.isAwaitingNextPage("menu"))
        assertFalse(memory.isEchoOfLastSubmit("menu", "1"))
    }

    @Test
    fun canonicalInvalidOverlay_mapsBackToStoredMenuInput() {
        val memory = UssdScreenSessionMemory()
        val menu = "1. Bundles\n2. My Account"
        memory.remember(menu, "99")

        val overlay = "Invalid choice. Try again.\n$menu"
        val canonical = UssdInvalidInput.canonicalFingerprint(overlay)
        assertEquals(menu, canonical)
        assertEquals("99", memory.inputFor(canonical))
        assertEquals("99", memory.lastInput())
    }
}
