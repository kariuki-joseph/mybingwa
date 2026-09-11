package com.onebingwa.app.offers.domain.port.outbound

import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface OfferVerificationPort {
    val verifications: Flow<List<OfferVerificationInfo>>
    suspend fun save(verification: OfferVerificationInfo)
    suspend fun findByOfferId(offerId: UUID, namespace: String? = null): OfferVerificationInfo?
    fun findByOfferIdSync(offerId: UUID, namespace: String? = null): OfferVerificationInfo?
    suspend fun findByCode(code: String, namespace: String? = null): OfferVerificationInfo?
    suspend fun deleteByOfferId(offerId: UUID, namespace: String? = null)
    suspend fun deleteByNamespace(namespace: String)
    suspend fun clear()
}
