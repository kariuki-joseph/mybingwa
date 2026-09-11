package com.onebingwa.app.domain.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MobileNumberTest {
    @Test
    fun `normalizes common Kenya forms`() {
        assertEquals("0712345678", MobileNumber.normalizeOrNull("0712345678"))
        assertEquals("0712345678", MobileNumber.normalizeOrNull("+254712345678"))
        assertEquals("0712345678", MobileNumber.normalizeOrNull("254712345678"))
        assertEquals("0712345678", MobileNumber.normalizeOrNull("712345678"))
        assertEquals("0112345678", MobileNumber.normalizeOrNull("0112345678"))
    }

    @Test
    fun `rejects invalid numbers`() {
        assertNull(MobileNumber.normalizeOrNull(""))
        assertNull(MobileNumber.normalizeOrNull("abc"))
        assertNull(MobileNumber.normalizeOrNull("0812345678"))
        assertNull(MobileNumber.normalizeOrNull("+12025550123"))
        assertFalse(MobileNumber.isValid("not-a-phone"))
        assertTrue(MobileNumber.isValid("0712345678"))
    }
}
