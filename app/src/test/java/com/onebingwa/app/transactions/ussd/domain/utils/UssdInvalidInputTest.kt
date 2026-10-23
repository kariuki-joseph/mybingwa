package com.onebingwa.app.transactions.ussd.domain.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UssdInvalidInputTest {

    @Test
    fun detectsCommonInvalidPhrases() {
        assertTrue(UssdInvalidInput.isInvalidScreen("Invalid input. Please try again"))
        assertTrue(UssdInvalidInput.isInvalidScreen("INVALID CHOICE"))
        assertTrue(UssdInvalidInput.isInvalidScreen("Wrong input\n1. Bundles"))
        assertTrue(UssdInvalidInput.isInvalidScreen("Incorrect input. Please retry"))
        assertTrue(UssdInvalidInput.isInvalidScreen("Invalid option. Try again."))
        assertFalse(UssdInvalidInput.isInvalidScreen("1. Bundles\n2. My Account"))
        assertFalse(UssdInvalidInput.isInvalidScreen(""))
    }

    @Test
    fun canonicalFingerprint_stripsInvalidBannerLines() {
        val menu = "1. Bundles\n2. My Account\n98:MORE"
        val withBanner = "Invalid input. Try again.\n$menu"
        assertEquals(menu, UssdInvalidInput.canonicalFingerprint(withBanner))
        assertEquals(menu, UssdInvalidInput.canonicalFingerprint(menu))
    }

    @Test
    fun canonicalFingerprint_invalidOnlyScreenBecomesBlank() {
        assertEquals("", UssdInvalidInput.canonicalFingerprint("Invalid choice. Try again."))
    }

    @Test
    fun offerScanner_delegatesToSharedDetector() {
        val scanner = OfferScanner()
        assertTrue(scanner.isInvalidInput("Invalid choice. Try again."))
        assertTrue(scanner.isInvalidInput("wrong input"))
        assertFalse(scanner.isInvalidInput("1. Buy bundle"))
    }
}
