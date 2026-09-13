package com.onebingwa.app.transactions.infrastructure.mapper

import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import com.onebingwa.app.testutil.fixtures.OfferFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.UUID

class TransactionMapperEphemeralOfferTest {

    @Test
    fun `omits offer FK for blank-namespace ephemeral offers`() {
        val ephemeral = Offer.create(
            id = UUID.randomUUID(),
            name = "Centrifugo USSD",
            ussdCode = "*123#",
            price = 0,
            type = OfferType.VOICE,
            namespace = "",
        )
        val entity = CommonFixtures.transaction(
            type = TransactionType.QUICK_DIAL,
            offer = ephemeral,
        ).toEntity()

        assertNull(entity.offerNamespace)
        assertNull(entity.offerId)
    }

    @Test
    fun `persists offer FK for namespaced installed offers`() {
        val installed = OfferFixtures.voiceOffer().copy(namespace = "group-a")
        val entity = CommonFixtures.transaction(offer = installed).toEntity()

        assertEquals("group-a", entity.offerNamespace)
        assertEquals(installed.id, entity.offerId)
        assertNotNull(entity.offerId)
    }
}
