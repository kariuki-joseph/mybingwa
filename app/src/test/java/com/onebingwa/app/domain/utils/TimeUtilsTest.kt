package com.onebingwa.app.domain.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class TimeUtilsTest {

    @Test
    fun `parses UTC instant into epoch millis`() {
        val expected = Instant.parse("2026-08-20T12:00:00Z").toEpochMilli()

        assertEquals(expected, "2026-08-20T12:00:00Z".toLocalTime())
    }

    @Test
    fun `parses offset instant into epoch millis`() {
        val expected = Instant.parse("2026-08-20T12:00:00Z").toEpochMilli()

        assertEquals(expected, "2026-08-20T15:00:00+03:00".toLocalTime())
    }

    @Test
    fun `parses naive local datetime in the device zone`() {
        val expected = LocalDateTime.parse("2026-08-20T15:00:00")
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        assertEquals(expected, "2026-08-20T15:00:00".toLocalTime())
    }

    @Test
    fun `trims surrounding whitespace before parsing`() {
        val expected = Instant.parse("2026-08-20T12:00:00Z").toEpochMilli()

        assertEquals(expected, "  2026-08-20T12:00:00Z  ".toLocalTime())
    }

    @Test
    fun `blank or invalid timestamps become null`() {
        assertNull("  ".toLocalTime())
        assertNull("not-a-time".toLocalTime())
        assertNull((null as String?).toLocalTime())
    }
}
