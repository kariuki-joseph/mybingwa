package com.example.bingwahybrid.data.offers.repository

import android.util.Log
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.data.offers.dao.OfferDao
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.utils.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

private const val TAG = "OfferRepositoryImpl"

class OfferRepositoryImpl @Inject constructor(
    private val offerDao: OfferDao,
    private val apiService: ApiService,
) : OfferRepository {

    override val offers: Flow<List<Offer>> =
        offerDao.getOffersFlow().map { offerEntities ->
            offerEntities.map { it.toDomain() }
        }

    override suspend fun addOffer(offer: Offer) {
        offerDao.insert(offer.toEntity())
    }

    override suspend fun addRemoteOffer(offer: Offer) {
        try {

        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun getOfferByPrice(price: Int): Offer? {
        return offerDao.getOfferByPrice(price)?.toDomain()
    }

    override suspend fun getDirtyOffers(): List<Offer> {
        return offerDao.getDirtyOffers().map { it.toDomain() }
    }

    override suspend fun getOfferById(id: UUID): Offer? {
        return offerDao.getOfferById(id)?.toDomain()
    }

    override suspend fun getAllOffers(): List<Offer> {
        return offerDao.getAllOffers().map { it.toDomain() }
    }

    override suspend fun getMyOnlineOffers(): List<Offer> {
        return try {
            val response = apiService.getMyOffers()
            if (!response.isSuccessful) {
                val messages = response.errorBody().toApiError()?.message ?: "Error fetching offers"
                throw Exception(messages)
            }
            response.body()?.data?.map { it.toDomain() } ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    override suspend fun deleteOffer(offer: Offer) {
        offerDao.deleteOfferById(offer.id)
    }

    override suspend fun updateOffer(updatedOffer: Offer): Offer {
        offerDao.update(updatedOffer.toEntity())
        return getOfferById(updatedOffer.id) ?: updatedOffer
    }

    override fun createSubscriptionOffer(amount: Int): Offer {
        return Offer(
            id = UUID.randomUUID(),
            name = "Subscription",
            ussdCode = Constants.AIRTIME_SUBSCRIPTION_USSD_CODE,
            price = amount,
            type = OfferType.VOICE,
            isActive = true
        )
    }

    override suspend fun deleteOfferById(offerId: UUID) {
        offerDao.deleteOfferById(offerId)
    }
}
