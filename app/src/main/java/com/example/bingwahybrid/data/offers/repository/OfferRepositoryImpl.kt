package com.example.bingwahybrid.data.offers.repository

import com.example.bingwahybrid.data.offers.dao.OfferDao
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.offers.repository.OfferSettingRepository
import com.example.bingwahybrid.domain.utils.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

private const val TAG = "OfferRepositoryImpl"

class OfferRepositoryImpl @Inject constructor(
    private val offerDao: OfferDao,
    private val apiService: ApiService,
    private val offerSettingRepository: OfferSettingRepository,
) : OfferRepository {
    override val offers: Flow<List<Offer>> = offerDao.getOffersFlow().map { offerEntities ->
        offerEntities.map { it.toDomain() }.map { offer ->
            val settings = offerSettingRepository.getSettingsForOffer(offer.id)
                .associate { it.key to it.value }
            offer.copy(settings = settings)
        }
    }

    override suspend fun addOffer(offer: Offer) {
        offerDao.insert(offer.toEntity())

        // Save settings
        offer.settings.forEach { (key, value) ->
            offerSettingRepository.updateSetting(offer.id, key, value)
        }
    }

    override suspend fun getOfferByPrice(price: Int): Offer? {
        return offerDao.getOfferByPrice(price)?.toDomain()?.let { offer ->
            // Load settings for the offer
            val settings = offerSettingRepository.getSettingsForOffer(offer.id)
                .associate { it.key to it.value }
            offer.copy(settings = settings)
        }
    }

    override suspend fun getOfferById(id: UUID): Offer? {
        return offerDao.getOfferById(id)?.toDomain()?.let { offer ->
            // Load settings for the offer
            val settings = offerSettingRepository.getSettingsForOffer(offer.id)
                .associate { it.key to it.value }
            offer.copy(settings = settings)
        }
    }

    override suspend fun getAllOffers(): List<Offer> {
        try {
            val localOffers = offerDao.getAllOffers()
            val offers = localOffers.map { it.toDomain() }

            // Load settings for all offers in one query
            val settingsMap = offerSettingRepository.getSettingsForOffers(offers.map { it.id })

            // Combine offers with their settings
            val offersWithSettings = offers.map { offer ->
                val settings = settingsMap[offer.id]?.associate { it.key to it.value } ?: emptyMap()
                offer.copy(settings = settings)
            }

            return offersWithSettings
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun getMyOnlineOffers(): List<Offer> {
        try {
            val response = apiService.getMyOffers()
            if (!response.isSuccessful) {
                val messages = response.errorBody().toApiError()?.message ?: "Error fetching offers"
                throw Exception(messages)
            }

            val apiResponse = response.body()
            val apiOffers = apiResponse?.data ?: emptyList()
            val offers = apiOffers.map { it.toDomain() }
            return offers
        } catch (_: Exception) {
            return emptyList()
        }
    }

    override suspend fun deleteOffer(offer: Offer) {
        // Delete settings first (will be cascaded by Room due to foreign key constraint)
        offerSettingRepository.deleteSettingsForOffer(offer.id)
        offerDao.deleteOfferById(offer.id)
    }

    override suspend fun updateOffer(updatedOffer: Offer): Offer {
        offerDao.update(updatedOffer.toEntity())

        // Update settings
        // First, get current settings
        val currentSettings = offerSettingRepository.getSettingsForOffer(updatedOffer.id)
            .associate { it.key to it.value }

        // Delete settings that are no longer present
        currentSettings.keys.filter { it !in updatedOffer.settings.keys }
            .forEach { key ->
                offerSettingRepository.deleteSetting(updatedOffer.id, key)
            }

        // Update or add new settings
        updatedOffer.settings.forEach { (key, value) ->
            offerSettingRepository.updateSetting(updatedOffer.id, key, value)
        }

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
        try {
            offerSettingRepository.deleteSettingsForOffer(offerId)
            offerDao.deleteOfferById(offerId)
        } catch (e: Exception) {
            throw e
        }
    }
}
