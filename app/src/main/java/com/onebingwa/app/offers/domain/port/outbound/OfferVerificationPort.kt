package com.onebingwa.app.offers.domain.port.outbound

import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface OfferVerificationPort {
    val verifications: Flow<List<OfferVerificationInfo>>
    suspend fun save(verification: OfferVerificationInfo)
    suspend fun findByOfferId(offerId: UUID): OfferVerificationInfo?
    fun findByOfferIdSync(offerId: UUID): OfferVerificationInfo?
    suspend fun findByCode(code: String): OfferVerificationInfo?
    suspend fun deleteByOfferId(offerId: UUID)
    suspend fun clear()
}