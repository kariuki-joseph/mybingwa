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
 */
interface OffersPort {
    val myOffers: Flow<List<Offer>>

    suspend fun getVerifiedOffers(): List<Pair<Offer, OfferVerificationInfo>>

    suspend fun createVerified(offer: Offer, verification: OfferVerificationInfo)

    /** Updates a local offer and replaces its verification payload. */
    suspend fun replaceVerified(offer: Offer, verification: OfferVerificationInfo)

    suspend fun updateOffer(offer: Offer): Offer

    suspend fun deleteOffer(offer: Offer)

    suspend fun findVerificationByOfferId(offerId: UUID): OfferVerificationInfo?

    suspend fun findExistingByCodeAndAmount(code: String, amount: Int): Offer?

    /**
     * Re-fetch remote verified offers and refresh locally saved ones matched by code.
     * Preserves each local offer's name and price; replaces verification steps and
     * other remote fields (ussd, type, version, etc.).
     *
     * @param offerCode optional hint from a push notification (for logging / callers).
     *   Sync always refreshes every locally saved verified offer that still exists remotely.
     */
    suspend fun syncSavedVerifiedOffers(offerCode: String? = null)

    suspend fun dryRun(
        templateOffer: Offer,
        verification: OfferVerificationInfo,
        phoneNumber: String,
    ): DryRunResult
}
