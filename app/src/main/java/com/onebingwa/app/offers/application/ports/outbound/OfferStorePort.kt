package com.onebingwa.app.offers.application.ports.outbound

import com.onebingwa.app.offers.domain.model.Offer
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface OfferStorePort {
    /** Local offers in the current namespace. */
    val offers: Flow<List<Offer>>

    suspend fun addOffer(offer: Offer)

    /** Local offers in [namespace], or the current namespace when omitted. */
    suspend fun getAllOffers(namespace: String? = null): List<Offer>
    suspend fun getOfferById(id: UUID, namespace: String? = null): Offer?
    suspend fun getOffer(namespace: String, id: UUID): Offer?
    fun getOfferSync(namespace: String, id: UUID): Offer?
    suspend fun findByCode(code: String, namespace: String? = null): Offer?
    fun findByCodeSync(code: String, namespace: String? = null): Offer?
    suspend fun deleteOffer(offer: Offer)
    suspend fun deleteOfferById(offerId: UUID, namespace: String? = null)
    suspend fun deleteOffer(namespace: String, offerId: UUID)
    suspend fun deleteOffersByNamespace(namespace: String)

    /** Replace one namespace's offers. Other namespaces are left untouched. */
    suspend fun replaceOffers(namespace: String, offers: List<Offer>)
    suspend fun clearLocalOffers()
    suspend fun clearAllOffers()
    suspend fun updateOffer(updatedOffer: Offer): Offer

    /**
     * Worker offer catalog for a group via the absolute HATEOAS `offers` href
     * from `GET /api/v1/worker/me`.
     */
    suspend fun getOffersByNamespace(namespace: String? = null): List<Offer>
}
