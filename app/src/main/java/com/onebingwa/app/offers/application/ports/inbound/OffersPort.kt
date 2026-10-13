package com.onebingwa.app.offers.application.ports.inbound

import com.onebingwa.app.offers.domain.model.Offer
import kotlinx.coroutines.flow.Flow
import java.util.UUID

/**
 * Application-facing port for My Offers / Signature Offers UI flows.
 *
 * Local reads default to the current namespace (joined group UUID) so callers
 * do not thread that id through every call.
 */
interface OffersPort {
    val myOffers: Flow<List<Offer>>

    /** Local offers in [namespace], or the current namespace when omitted. */
    suspend fun getOffers(namespace: String? = null): List<Offer>

    /** Local offer in [namespace], or the current namespace when omitted. */
    suspend fun getOffer(id: UUID, namespace: String? = null): Offer?

    /** Persists a new local offer (namespaced to the current group when blank). */
    suspend fun saveOffer(offer: Offer)

    /** Replaces an existing local offer and its USSD steps. */
    suspend fun replaceOffer(offer: Offer)

    suspend fun updateOffer(offer: Offer): Offer

    suspend fun deleteOffer(offer: Offer)

    /** Wipes locally cached offers for the current namespace only. */
    suspend fun clearLocalClusterOffers()

    /** Removes only the given offer ids. */
    suspend fun clearOffersByIds(offerIds: Collection<String>)

    /** Removes every local offer for one namespace. */
    suspend fun clearOffersByNamespace(namespace: String)

    suspend fun findLocalById(offerId: String): Offer?

    suspend fun findByCode(code: String, namespace: String? = null): Offer?

    suspend fun findExistingByCodeAndAmount(code: String, amount: Int): Offer?

    /**
     * Re-fetch this group’s offers using the backend HATEOAS offers href and
     * refresh locally saved ones matched by catalog UUID. Replaces USSD and steps.
     *
     * Defaults to the current namespace. Sync never deletes another namespace.
     */
    suspend fun syncSavedOffers(offerCode: String? = null, namespace: String? = null)
}
