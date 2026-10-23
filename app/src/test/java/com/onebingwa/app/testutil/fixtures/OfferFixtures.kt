package com.onebingwa.app.testutil.fixtures

import com.onebingwa.app.offers.domain.enums.StepType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferSettings
import com.onebingwa.app.offers.domain.model.OfferStep
import java.util.UUID

object OfferFixtures {
    fun create(
        id: UUID = UUID.randomUUID(),
        ussdCode: String = "*180*5*1#",
        code: String = id.toString(),
        version: Int = 0,
        namespace: String = "",
        settings: OfferSettings = OfferSettings(
            numberOfRetries = OfferSettings.DEFAULT_NUMBER_OF_RETRIES,
        ),
        steps: List<OfferStep> = listOf(OfferStep.reconstitute(type = StepType.SELECT)),
    ): Offer = Offer.reconstitute(
        id = id,
        ussdCode = ussdCode,
        code = code,
        version = version,
        steps = steps,
        settings = settings,
        namespace = namespace,
    )

    fun verifiedDataOffer(id: UUID = UUID.randomUUID()): Offer =
        create(id = id, ussdCode = "*180*5*1#")

    fun voiceOffer(): Offer =
        create(ussdCode = "*544*1#")

    fun dataOffer(): Offer =
        create(ussdCode = "*180*5*1#")
}
