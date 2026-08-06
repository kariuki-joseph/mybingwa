package com.onebingwa.app.domain.offers.repository

import com.onebingwa.app.domain.offers.model.OfferVerificationInfo
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface OfferVerificationRepository {
    val verifications: Flow<List<OfferVerificationInfo>>
    suspend fun save(verification: OfferVerificationInfo)
    suspend fun findByOfferId(offerId: UUID): OfferVerificationInfo?
    suspend fun deleteByOfferId(offerId: UUID)
    suspend fun clear()
}