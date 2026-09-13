package com.onebingwa.app.offers.domain.model

import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.offers.domain.enums.StepType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class OfferAggregateTest {

    @Test
    fun `create rejects blank ussd and negative price`() {
        val blank = runCatching {
            Offer.create(
                id = UUID.randomUUID(),
                name = "Data",
                ussdCode = " ",
                price = 10,
                type = OfferType.DATA,
            )
        }.exceptionOrNull()
        val negative = runCatching {
            Offer.create(
                id = UUID.randomUUID(),
                name = "Data",
                ussdCode = "*180*5*1#",
                price = -1,
                type = OfferType.DATA,
            )
        }.exceptionOrNull()

        assertTrue(blank is IllegalArgumentException)
        assertEquals("Offer requires a ussdCode", blank?.message)
        assertTrue(negative is IllegalArgumentException)
        assertEquals("Offer price must be non-negative", negative?.message)
    }

    @Test
    fun `create rejects strict mode without phone placeholder`() {
        val error = runCatching {
            Offer.create(
                id = UUID.randomUUID(),
                name = "Data",
                ussdCode = "*180*5*1#",
                price = 100,
                type = OfferType.DATA,
                strictMode = true,
                completionMessage = "Done for customer",
            )
        }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
        assertTrue(error?.message?.contains(Offer.PHONE_PLACEHOLDER) == true)
    }

    @Test
    fun `isBingwaOffer and awaitingCompletionMessage stay on the aggregate`() {
        val offer = Offer.create(
            id = UUID.randomUUID(),
            name = "Bingwa",
            ussdCode = "*180*5*1#",
            price = 100,
            type = OfferType.DATA,
            strictMode = true,
            completionMessage = "Done @phone",
        )

        assertTrue(offer.isBingwaOffer())
        assertTrue(offer.canEnableStrictMode())
        assertTrue(offer.awaitingCompletionMessage())
    }

    @Test
    fun `reconstitute loads legacy strict offers without placeholder`() {
        val loaded = Offer.reconstitute(
            id = UUID.randomUUID(),
            name = "Legacy",
            ussdCode = "",
            price = -5,
            type = OfferType.DATA,
            strictMode = true,
            completionMessage = "no placeholder",
        )

        assertTrue(loaded.strictMode)
        assertFalse(loaded.canEnableStrictMode())
        assertEquals(-5, loaded.price)
    }

    @Test
    fun `verification create requires steps and code`() {
        val error = runCatching {
            OfferVerificationInfo.create(
                offerId = UUID.randomUUID(),
                code = " ",
                version = 1,
                steps = emptyList(),
            )
        }.exceptionOrNull()
        val ok = OfferVerificationInfo.create(
            offerId = UUID.randomUUID(),
            code = "*180#",
            version = 1,
            steps = listOf(OfferStep(type = StepType.SELECT, pattern = "1")),
        )

        assertTrue(error is IllegalArgumentException)
        assertEquals("*180#", ok.code)
    }
}
