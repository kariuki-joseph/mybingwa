package com.example.bingwahybrid.domain.sms.usecases

import com.example.bingwahybrid.domain.utils.normalizeNameSearchKey
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import javax.inject.Inject
@HiltAndroidTest
class MpesaSenderNameWithNewlinesTest : UseCaseHiltTest() {

    @Inject
    lateinit var extractMessageDetails: ExtractMessageDetailsUseCase

    @Test
    fun `mpesa send money extracts name when newline separates name and phone`() {
        val message =
            "TJ7ABC123XY Confirmed. You have received Ksh1000.00 from JOHN DOE\n0712345678 " +
                "on 13/7/26 at 1:45 PM. New M-PESA balance is Ksh5000.00."

        val result = extractMessageDetails(message)

        assertNotEquals("Unknown", result.senderName)
        assertEquals("JOHN DOE", result.senderName)
        assertEquals("john doe", normalizeNameSearchKey(result.senderName))
        assertEquals("0712345678", result.senderPhone)
    }

    @Test
    fun `mpesa send money extracts name when CRLF separates name and phone`() {
        val message =
            "TJ7ABC123XY Confirmed. You have received Ksh1000.00 from JOHN DOE\r\n0712345678 " +
                "on 13/7/26 at 1:45 PM. New M-PESA balance is Ksh5000.00."

        val result = extractMessageDetails(message)

        assertNotEquals("Unknown", result.senderName)
        assertEquals("JOHN DOE", result.senderName)
        assertEquals("john doe", normalizeNameSearchKey(result.senderName))
        assertEquals("0712345678", result.senderPhone)
    }

    @Test
    fun `mpesa send money extracts three-word name when newline separates name and phone`() {
        val message =
            "TK9XYZ987AB Confirmed. You have received Ksh250.00 from JANE WAMBUI KAMAU\n0712345678 " +
                "on 13/7/26 at 2:10 PM. New M-PESA balance is Ksh1200.00."

        val result = extractMessageDetails(message)

        assertNotEquals("Unknown", result.senderName)
        assertEquals("JANE WAMBUI KAMAU", result.senderName)
        assertEquals("jane wambui kamau", normalizeNameSearchKey(result.senderName))
    }

    @Test
    fun `till extracts name when newline separates phone and name`() {
        val message =
            "TK1ABC123XY Confirmed. Ksh500.00 received from 0712345678\nJOHN DOE. " +
                "New Till balance is Ksh2000.00 on 13/7/26 at 1:45 PM."

        val result = extractMessageDetails(message)

        assertNotEquals("Unknown", result.senderName)
        assertEquals("JOHN DOE", result.senderName)
        assertEquals("john doe", normalizeNameSearchKey(result.senderName))
        assertEquals("0712345678", result.senderPhone)
    }

    @Test
    fun `till extracts name when CRLF separates phone and name`() {
        val message =
            "TK1ABC123XY Confirmed. Ksh500.00 received from 0712345678\r\nJOHN DOE. " +
                "New Till balance is Ksh2000.00 on 13/7/26 at 1:45 PM."

        val result = extractMessageDetails(message)

        assertNotEquals("Unknown", result.senderName)
        assertEquals("JOHN DOE", result.senderName)
        assertEquals("john doe", normalizeNameSearchKey(result.senderName))
    }

    @Test
    fun `till extracts three-word name when newline separates phone and name`() {
        val message =
            "TK1ABC123XY Confirmed. Ksh500.00 received from 0712345678\nMARY ANN NJERI. " +
                "New Till balance is Ksh2000.00 on 13/7/26 at 1:45 PM."

        val result = extractMessageDetails(message)

        assertNotEquals("Unknown", result.senderName)
        assertEquals("MARY ANN NJERI", result.senderName)
        assertEquals("mary ann njeri", normalizeNameSearchKey(result.senderName))
    }

    @Test
    fun `till extracts name when newline appears inside the sender name`() {
        val message =
            "TK1ABC123XY Confirmed. Ksh500.00 received from 0712345678 JOHN\nDOE. " +
                "New Till balance is Ksh2000.00 on 13/7/26 at 1:45 PM."

        val result = extractMessageDetails(message)

        assertNotEquals("Unknown", result.senderName)
        assertEquals("john doe", normalizeNameSearchKey(result.senderName))
    }
}
