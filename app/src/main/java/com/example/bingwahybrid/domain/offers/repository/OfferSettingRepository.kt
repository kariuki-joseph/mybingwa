package com.example.bingwahybrid.domain.offers.repository

import com.example.bingwahybrid.domain.enums.OfferSettingKey
import com.example.bingwahybrid.domain.offers.model.OfferSetting
import java.util.UUID

interface OfferSettingRepository {
    suspend fun getSettingsForOffer(offerId: UUID): List<OfferSetting>
    suspend fun getSetting(offerId: UUID, key: OfferSettingKey): OfferSetting?
    suspend fun updateSetting(offerId: UUID, key: OfferSettingKey, value: String): OfferSetting
    suspend fun deleteSetting(offerId: UUID, key: OfferSettingKey)
    suspend fun deleteSettingsForOffer(offerId: UUID)
    suspend fun getSettingValue(offerId: UUID, key: OfferSettingKey): String?
    // New methods for efficient batch fetching
    suspend fun getSettingsForOffers(offerIds: List<UUID>): Map<UUID, List<OfferSetting>>
    suspend fun getSettingsByKeyForOffers(offerIds: List<UUID>, key: OfferSettingKey): Map<UUID, OfferSetting>
}