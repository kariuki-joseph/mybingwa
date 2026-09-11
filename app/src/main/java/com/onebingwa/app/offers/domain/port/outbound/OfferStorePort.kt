package com.onebingwa.app.offers.domain.port.outbound

import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface OfferStorePort {
    /** Local offers in the current namespace. */
    val offers: Flow<List<Offer>>

    suspend fun addOffer(offer: Offer)
    suspend fun addOfferRemote(offer: Offer)
    suspend fun remoteSync(offer: Offer)

    /** Local offers in [namespace], or the current namespace when omitted. */
    suspend fun getAllOffers(namespace: String? = null): List<Offer>

    suspend fun getRemoteOffers(channel: String? = null): List<Offer>
    suspend fun getOfferByPrice(price: Int, namespace: String? = null): Offer?
    suspend fun getDirtyOffers(): List<Offer>
    suspend fun markOfferAsClean(id: UUID, namespace: String? = null)
    suspend fun getOfferById(id: UUID, namespace: String? = null): Offer?
    suspend fun getOffer(namespace: String, id: UUID): Offer?
    suspend fun deleteOffer(offer: Offer)
    suspend fun deleteOfferRemote(offerId: UUID)
    suspend fun deleteOfferById(offerId: UUID, namespace: String? = null)
    suspend fun deleteOffer(namespace: String, offerId: UUID)
    suspend fun deleteOffersByNamespace(namespace: String)
    suspend fun clearLocalOffers()
    suspend fun updateOffer(updatedOffer: Offer): Offer
    fun createSubscriptionOffer(amount: Int): Offer
    suspend fun addChannelToOffer(offerId: UUID, channel: String)
    suspend fun removeChannelFromOffer(offerId: UUID, channel: String)

    /** Remote Signature Offers catalog (not namespace-scoped). */
    suspend fun getSignatureOffers(): List<Pair<Offer, OfferVerificationInfo>>
}
