package com.example.bingwahybrid.domain.offers.model

import java.util.UUID

data class OfferVerificationInfo(
    val offerId: UUID,
    val code: String,
    val version: Int,
    val maxPagination: Int = 5,
    val steps: List<VerifiedOfferStep>
)