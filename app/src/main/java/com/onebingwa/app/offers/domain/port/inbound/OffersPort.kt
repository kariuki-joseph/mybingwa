package com.onebingwa.app.offers.domain.port.inbound

import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import kotlinx.coroutines.flow.Flow
import java.util.UUID

data class DryRunResult(
    val success: Boolean,
    val message: String,
)

/**
 * Application-facing port for My Offers / Signature Offers UI flows.
 *
 * Local reads default to the current namespace (joined group UUID) so callers
 * do not thread that id through every call.
 */
interface OffersPort {
    val myOffers: Flow<List<Offer>>

    /** Remote Signature Offers catalog (not namespace-scoped). */
    suspend fun getSignatureOffers(): List<Pair<Offer, OfferVerificationInfo>>

    /**
     * Local offers in [namespace], or the current namespace when omitted.
     * Includes verification when present.
     */
    suspend fun getOffers(namespace: String? = null): List<Pair<Offer, OfferVerificationInfo>>

    /** Local offer in [namespace], or the current namespace when omitted. */
    suspend fun getOffer(id: UUID, namespace: String? = null): Offer?

    suspend fun createVerified(offer: Offer, verification: OfferVerificationInfo)

    /** Updates a local offer and replaces its verification payload. */
    suspend fun replaceVerified(offer: Offer, verification: OfferVerificationInfo)

    suspend fun updateOffer(offer: Offer): Offer

    suspend fun deleteOffer(offer: Offer)

    /** Wipes locally cached offers for the current namespace only. */
    suspend fun clearLocalClusterOffers()

    /** Removes only the given offer ids and their verification payloads. */
    suspend fun clearOffersByIds(offerIds: Collection<String>)

    /** Removes every local offer, setting, rule, and verification for one namespace. */
    suspend fun clearOffersByNamespace(namespace: String)

    suspend fun findLocalById(offerId: String): Offer?

    suspend fun findVerificationByOfferId(offerId: UUID, namespace: String? = null): OfferVerificationInfo?

    suspend fun findExistingByCodeAndAmount(code: String, amount: Int): Offer?

    /**
     * Re-fetch remote offers and refresh locally saved ones matched by code.
     * Preserves each local offer's name and price; replaces verification steps and
     * other remote fields (ussd, type, version, etc.).
     *
     * Defaults to the current namespace. Sync never deletes another namespace.
     */
    suspend fun syncSavedOffers(offerCode: String? = null, namespace: String? = null)

    suspend fun dryRun(
        templateOffer: Offer,
        verification: OfferVerificationInfo,
        phoneNumber: String,
    ): DryRunResult
}
