package com.onebingwa.app.ports.outbound

import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface OfferStorePort {
    /** Local offers in the current namespace. */
    val offers: Flow<List<Offer>>

    suspend fun addOffer(offer: Offer)

    /** Local offers in [namespace], or the current namespace when omitted. */
    suspend fun getAllOffers(namespace: String? = null): List<Offer>

    suspend fun getOfferByPrice(price: Int, namespace: String? = null): Offer?
    suspend fun getOfferById(id: UUID, namespace: String? = null): Offer?
    suspend fun getOffer(namespace: String, id: UUID): Offer?
    suspend fun deleteOffer(offer: Offer)
    suspend fun deleteOfferById(offerId: UUID, namespace: String? = null)
    suspend fun deleteOffer(namespace: String, offerId: UUID)
    suspend fun deleteOffersByNamespace(namespace: String)
    suspend fun clearLocalOffers()
    suspend fun updateOffer(updatedOffer: Offer): Offer

    /**
     * Worker offer catalog for a group via the absolute HATEOAS `offers` href
     * from `GET /api/v1/worker/me`.
     */
    suspend fun getWorkerOfferCatalog(namespace: String? = null): List<Pair<Offer, OfferVerificationInfo>>
}
