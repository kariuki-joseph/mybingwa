package com.onebingwa.app.engagebot.domain.model

import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import com.onebingwa.app.transactions.domain.model.TransactionParty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class EngageBotSessionTest {

    @Test
    fun `create rejects blank customer phone`() {
        val error = runCatching {
            EngageBotSession.create(
                customer = TransactionParty(phone = " ", name = "x"),
                transaction = CommonFixtures.transaction(),
            )
        }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
        assertEquals("EngageBot session requires a customer phone", error?.message)
    }

    @Test
    fun `create requires offer for top-up sessions`() {
        val error = runCatching {
            EngageBotSession.create(
                customer = TransactionParty.of("0712345678"),
                transaction = CommonFixtures.transaction(offer = null),
                isTopUp = true,
            )
        }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
        assertEquals("Top-up EngageBot session requires an offer", error?.message)
    }

    @Test
    fun `requiredTopUpAmount uses offer price minus engaged amount`() {
        val offer = Offer.reconstitute(
            id = UUID.randomUUID(),
            name = "Data",
            ussdCode = "*180*5*1#",
            price = 100,
            type = OfferType.DATA,
        )
        val session = EngageBotSession.create(
            customer = TransactionParty.of("0712345678"),
            transaction = CommonFixtures.transaction(offer = offer, amount = 100),
            engagedAmount = 40,
            isTopUp = true,
        )

        assertEquals(60, session.requiredTopUpAmount())
        assertTrue(session.isTopUpSession())
    }

    @Test
    fun `reconstitute loads imperfect sessions`() {
        val loaded = EngageBotSession.reconstitute(
            customer = TransactionParty(phone = "", name = ""),
            transaction = CommonFixtures.transaction(offer = null),
            engagedAmount = -1,
            isTopUp = true,
        )

        assertEquals(-1, loaded.engagedAmount)
        assertTrue(loaded.isTopUp)
    }
}
