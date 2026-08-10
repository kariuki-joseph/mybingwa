package com.onebingwa.app.offers.domain.port.outbound

import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface OfferStorePort {
    val offers: Flow<List<Offer>>
    suspend fun addOffer(offer: Offer)
    suspend fun addOfferRemote(offer: Offer)
    suspend fun remoteSync(offer: Offer)
    suspend fun getAllOffers(): List<Offer>
    suspend fun getRemoteOffers(channel: String? = null): List<Offer>
    suspend fun getOfferByPrice(price: Int): Offer?
    suspend fun getDirtyOffers(): List<Offer>
    suspend fun markOfferAsClean(id: UUID)
    suspend fun getOfferById(id: UUID): Offer?
    suspend fun deleteOffer(offer: Offer)
    suspend fun deleteOfferRemote(offerId: UUID)
    suspend fun deleteOfferById(offerId: UUID)
    suspend fun updateOffer(updatedOffer: Offer): Offer
    fun createSubscriptionOffer(amount: Int): Offer
    suspend fun addChannelToOffer(offerId: UUID, channel: String)
    suspend fun removeChannelFromOffer(offerId: UUID, channel: String)
    suspend fun getVerifiedOffers(): List<Pair<Offer, OfferVerificationInfo>>
}