package com.onebingwa.app.offers.domain.model

import java.util.UUID

class Offer private constructor(
    val id: UUID,
    val namespace: String,
    val ussdCode: String,
    val code: String,
    val version: Int,
    val steps: List<OfferStep>,
    val settings: OfferSettings,
) {
    fun copy(
        id: UUID = this.id,
        namespace: String = this.namespace,
        ussdCode: String = this.ussdCode,
        code: String = this.code,
        version: Int = this.version,
        steps: List<OfferStep> = this.steps,
        settings: OfferSettings = this.settings,
    ): Offer = Offer(
        id = id,
        namespace = namespace,
        ussdCode = ussdCode,
        code = code,
        version = version,
        steps = steps,
        settings = settings,
    )

    companion object {
        fun create(
            id: UUID = UUID.randomUUID(),
            ussdCode: String,
            code: String,
            version: Int = 0,
            steps: List<OfferStep> = emptyList(),
            namespace: String = "system",
            settings: OfferSettings = OfferSettings(
                numberOfRetries = OfferSettings.DEFAULT_NUMBER_OF_RETRIES,
            ),
        ): Offer {
            val trimmedUssd = ussdCode.trim()
            val trimmedCode = code.trim()

            require(trimmedUssd.isNotEmpty()) { "Offer requires a ussdCode" }
            require(trimmedCode.isNotEmpty()) { "Offer requires a code" }
            require(version >= 0) { "Offer version must be non-negative" }

            return Offer(
                id = id,
                namespace = namespace.trim(),
                ussdCode = trimmedUssd,
                code = trimmedCode,
                version = version,
                steps = steps,
                settings = settings,
            )
        }

        fun reconstitute(
            id: UUID,
            namespace: String,
            ussdCode: String,
            code: String,
            version: Int,
            steps: List<OfferStep>,
            settings: OfferSettings = OfferSettings.EMPTY,
        ): Offer = Offer(
            id = id,
            namespace = namespace,
            ussdCode = ussdCode,
            code = code,
            version = version,
            steps = steps,
            settings = settings,
        )
    }
}
