package com.example.bingwahybrid.domain.sms.usecases

import com.example.bingwahybrid.domain.sms.messageextractor.UnmaskedTransactionMessageExtractor
import com.example.bingwahybrid.domain.utils.normalizeNameSearchKey
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class MpesaSenderNameWithSpacesTest : UseCaseHiltTest() {

    @Inject
    lateinit var extractMessageDetails: ExtractMessageDetailsUseCase

    @Test
    fun `mpesa personal receive extracts two-word name and normalizes search key`() {
        val message =
            "TJ7ABC123XY Confirmed. You have received Ksh1000.00 from JOHN     \n Mwaniki DOE 0712345678 " +
                "on 13/7/26 at 1:45 PM. New M-PESA balance is Ksh5000.00."

        val result = extractMessageDetails(message)

        assertNotEquals("Unknown", result.senderName)
        assertEquals("JOHN Mwaniki DOE", result.senderName)
        assertEquals("john doe", normalizeNameSearchKey(result.senderName))
        assertEquals("0712345678", result.senderPhone)
    }

    @Test
    fun `mpesa personal receive extracts three-word name and does not fall back to Unknown`() {
        val message =
            "TK9XYZ987AB Confirmed. You have received Ksh250.00 from JANE WAMBUI KAMAU 0712345678 " +
                "on 13/7/26 at 2:10 PM. New M-PESA balance is Ksh1200.00."

        val result = extractMessageDetails(message)

        assertNotEquals("Unknown", result.senderName)
        assertEquals("JANE WAMBUI KAMAU", result.senderName)
        assertEquals("jane wambui kamau", normalizeNameSearchKey(result.senderName))
    }

    @Test
    fun `mpesa personal receive collapses extra spaces in name for search key`() {
        val message =
            "TJ7ABC123XY Confirmed. You have received Ksh100.00 from JOHN  DOE 0712345678 " +
                "on 13/7/26 at 1:45 PM. New M-PESA balance is Ksh5000.00."

        val result = extractMessageDetails(message)

        assertNotEquals("Unknown", result.senderName)
        assertTrue(
            "Expected extracted name to contain JOHN and DOE, got: ${result.senderName}",
            result.senderName.contains("JOHN") && result.senderName.contains("DOE"),
        )
        assertEquals("john doe", normalizeNameSearchKey(result.senderName))
    }

    @Test
    fun `till message extracts spaced sender name and does not fall back to Unknown`() {
        val message =
            "TK1ABC123XY Confirmed. Ksh500.00 received from 0712345678 JOHN DOE. " +
                "New Till balance is Ksh2000.00 on 13/7/26 at 1:45 PM."

        val result = extractMessageDetails(message)

        assertNotEquals("Unknown", result.senderName)
        assertEquals("JOHN DOE", result.senderName)
        assertEquals("john doe", normalizeNameSearchKey(result.senderName))
    }

    @Test
    fun `till message extracts three-word sender name`() {
        val message =
            "TK1ABC123XY Confirmed. Ksh500.00 received from 0712345678 MARY ANN NJERI. " +
                "New Till balance is Ksh2000.00 on 13/7/26 at 1:45 PM."

        val result = extractMessageDetails(message)

        assertNotEquals("Unknown", result.senderName)
        assertEquals("MARY ANN NJERI", result.senderName)
        assertEquals("mary ann njeri", normalizeNameSearchKey(result.senderName))
    }

    @Test
    fun `paybill message extracts spaced sender name and does not fall back to Unknown`() {
        val message =
            "PK1ABC123XY Confirmed. Ksh200.00 received from JANE WAMBUI 07******78. " +
                "Account Number 07 123 45678 New Utility Balance is Ksh1000.00 " +
                "on 13/7/26 at 1:45 PM."

        val result = extractMessageDetails(message)

        assertNotEquals("Unknown", result.senderName)
        assertEquals("JANE WAMBUI", result.senderName)
        assertEquals("jane wambui", normalizeNameSearchKey(result.senderName))
    }

    @Test
    fun `paybill message extracts three-word sender name`() {
        val message =
            "PK1ABC123XY Confirmed. Ksh200.00 received from PETER OTIENO ODHIAMBO 07******78. " +
                "Account Number 0712345678 New Utility Balance is Ksh1000.00 " +
                "on 13/7/26 at 1:45 PM."

        val result = extractMessageDetails(message)

        assertNotEquals("Unknown", result.senderName)
        assertEquals("PETER OTIENO ODHIAMBO", result.senderName)
        assertEquals("peter otieno odhiambo", normalizeNameSearchKey(result.senderName))
    }

    @Test
    fun `unmask reply extracts spaced sender name and does not fall back to Unknown`() {
        // Unmask extractor is not routed via ExtractMessageDetailsUseCase; exercise it directly.
        val extractor = UnmaskedTransactionMessageExtractor()
        val message =
            "Your request for M-PESA Transaction ID TJ7ABC123XY has been approved. " +
                "here are the details 0712345678 - JOHN DOE"

        val result = extractor.extractDetails(message)

        assertNotEquals("Unknown", result.senderName)
        assertEquals("JOHN DOE", result.senderName)
        assertEquals("john doe", normalizeNameSearchKey(result.senderName))
        assertEquals("0712345678", result.senderPhone)
    }

    @Test
    fun `unmask reply extracts three-word sender name`() {
        val extractor = UnmaskedTransactionMessageExtractor()
        val message =
            "Your request for M-PESA Transaction ID TJ7ABC123XY has been approved. " +
                "here are the details 0712345678 - JANE WAMBUI KAMAU"

        val result = extractor.extractDetails(message)

        assertNotEquals("Unknown", result.senderName)
        assertEquals("JANE WAMBUI KAMAU", result.senderName)
        assertEquals("jane wambui kamau", normalizeNameSearchKey(result.senderName))
    }
}
