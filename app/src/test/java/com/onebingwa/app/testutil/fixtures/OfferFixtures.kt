package com.onebingwa.app.testutil.fixtures

import com.onebingwa.app.offers.domain.enums.OfferTag
import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.offers.domain.model.Offer
import java.util.UUID

object OfferFixtures {
    fun create(
        id: UUID = UUID.randomUUID(),
        name: String = "Test Offer",
        ussdCode: String = "*180*5*1#",
        price: Int = 100,
        type: OfferType = OfferType.DATA,
        tag: OfferTag? = null,
        isActive: Boolean = true,
        isVerified: Boolean = false,
        strictMode: Boolean = false,
        completionMessage: String? = null,
        namespace: String = "",
    ): Offer = Offer(
        id = id,
        name = name,
        ussdCode = ussdCode,
        price = price,
        type = type,
        tag = tag,
        isActive = isActive,
        isVerified = isVerified,
        strictMode = strictMode,
        completionMessage = completionMessage,
        namespace = namespace,
    )

    fun verifiedDataOffer(id: UUID = UUID.randomUUID()): Offer =
        create(
            id = id,
            name = "Verified Data",
            type = OfferType.DATA,
            isVerified = true,
        )

    fun voiceOffer(price: Int = 50): Offer =
        create(
            name = "Voice Bundle",
            ussdCode = "*544*1#",
            price = price,
            type = OfferType.VOICE,
        )

    fun dataOffer(price: Int = 100): Offer =
        create(
            name = "Data Bundle",
            price = price,
            type = OfferType.DATA,
        )
}
