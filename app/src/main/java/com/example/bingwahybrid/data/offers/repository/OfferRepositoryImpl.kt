package com.example.bingwahybrid.data.offers.repository

import android.content.Context
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.features.mappers.toDomain
import com.example.bingwahybrid.data.devices.mappers.toDomain
import com.example.bingwahybrid.data.auth.mappers.toDomain
import com.example.bingwahybrid.data.auth.mappers.toEntity
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.data.offers.dao.OfferDao
import com.example.bingwahybrid.data.offers.request.SyncOfferRequest
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.utils.Constants
import com.example.bingwahybrid.data.offers.workers.managers.OfferWorkManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

private const val TAG = "OfferRepositoryImpl"

class OfferRepositoryImpl @Inject constructor(
    private val context: Context,
    private val offerDao: OfferDao,
    private val apiService: ApiService,
) : OfferRepository {

    override val offers: Flow<List<Offer>> =
        offerDao.getOffersFlow().map { offerEntities ->
            offerEntities.map { it.toDomain() }
        }

    override suspend fun addOffer(offer: Offer) {
        offerDao.insert(offer.toEntity())
        OfferWorkManager.scheduleSync(context)
    }

    override suspend fun remoteSync(offer: Offer) {
        try {
            val request = SyncOfferRequest(
                id = offer.id,
                name = offer.name,
                ussdCode = offer.ussdCode,
                price = offer.price,
                type = offer.type,
                tag = offer.tag,
                isActive = offer.isActive
            )

            val response = apiService.syncOffer(request)

            if (!response.isSuccessful) {
                val messages = response.errorBody().toApiError()?.message ?: "Error syncing offer"
                throw Exception(messages)
            }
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
        OfferWorkManager.scheduleDelete(context, offer.id)
    }

    override suspend fun updateOffer(updatedOffer: Offer): Offer {
        val dirtyOffer = updatedOffer.copy(isDirty = true)
        offerDao.update(dirtyOffer.toEntity())
        OfferWorkManager.scheduleSync(context)
        return getOfferById(updatedOffer.id) ?: dirtyOffer
    }

    override suspend fun markOfferAsClean(id: UUID) {
        offerDao.markAsClean(id)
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
        OfferWorkManager.scheduleDelete(context, offerId)
    }

    override suspend fun deleteRemoteOffer(offerId: UUID) {
      apiService.deleteOffer(offerId.toString())
    }
}
