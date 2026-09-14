package com.onebingwa.app.offers.domain.model

import java.util.UUID

/**
 * Device-side offer recipe. Identity plus what is required to run USSD.
 * Catalog metadata (name, price, type, version) is not stored.
 */
data class LocalOffer(
    val id: UUID,
    val ussdCode: String,
    val steps: List<OfferStep>,
    val namespace: String = "",
)
