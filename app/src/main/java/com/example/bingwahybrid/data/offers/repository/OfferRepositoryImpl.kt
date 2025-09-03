package com.example.bingwahybrid.data.offers.repository

import com.example.bingwahybrid.data.local.dao.OfferDao
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.enums.OfferType
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.offers.repository.OfferSettingRepository
import com.example.bingwahybrid.domain.utils.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import javax.inject.Inject

private const val TAG = "OfferRepositoryImpl"

class OfferRepositoryImpl @Inject constructor(
    private val offerDao: OfferDao,
    private val apiService: ApiService,
    private val offerSettingRepository: OfferSettingRepository,
) : OfferRepository {
    private val _offers = MutableStateFlow<List<Offer>>(emptyList())
    override val offers: StateFlow<List<Offer>> = _offers.asStateFlow()

    override suspend fun addOffer(offer: Offer) {
        offerDao.insert(offer.toEntity())

        // Save settings
        offer.settings.forEach { (key, value) ->
            offerSettingRepository.updateSetting(offer.id, key, value)
        }

        _offers.update { currentOffers -> currentOffers + offer }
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

            _offers.value = offersWithSettings
            return offersWithSettings
        } catch (e: Exception) {
            _offers.value = emptyList()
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
        } catch (e: Exception) {
            _offers.value = emptyList()
            return emptyList()
        }
    }

    override suspend fun deleteOffer(offer: Offer) {
        // Delete settings first (will be cascaded by Room due to foreign key constraint)
        offerSettingRepository.deleteSettingsForOffer(offer.id)
        offerDao.deleteOfferById(offer.id)
        _offers.update { currentOffers -> currentOffers.filter { it.id != offer.id } }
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

        _offers.update { currentOffers ->
            currentOffers.map { if (it.id == updatedOffer.id) updatedOffer else it }
        }

        // Return the updated offer with all settings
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
