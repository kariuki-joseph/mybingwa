package com.example.bingwahybrid.data.offers.repository

import com.example.bingwahybrid.data.offers.dao.OfferSettingDao
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.domain.enums.OfferSettingKey
import com.example.bingwahybrid.domain.offers.model.OfferSetting
import com.example.bingwahybrid.domain.offers.repository.OfferSettingRepository
import java.util.UUID
import javax.inject.Inject

class OfferSettingRepositoryImpl @Inject constructor(
    private val offerSettingDao: OfferSettingDao
) : OfferSettingRepository {

    override suspend fun getSettingsForOffer(offerId: UUID): List<OfferSetting> {
        return offerSettingDao.getSettingsForOffer(offerId).map { it.toDomain() }
    }

    override suspend fun getSetting(offerId: UUID, key: OfferSettingKey): OfferSetting? {
        return offerSettingDao.getSetting(offerId, key)?.toDomain()
    }

    override suspend fun updateSetting(offerId: UUID, key: OfferSettingKey, value: String): OfferSetting {
        val setting = OfferSetting(
            offerId = offerId,
            key = key,
            value = value
        )
        offerSettingDao.insert(setting.toEntity())
        return setting
    }

    override suspend fun deleteSetting(offerId: UUID, key: OfferSettingKey) {
        offerSettingDao.deleteSetting(offerId, key)
    }

    override suspend fun deleteSettingsForOffer(offerId: UUID) {
        offerSettingDao.deleteSettingsForOffer(offerId)
    }

    override suspend fun getSettingValue(offerId: UUID, key: OfferSettingKey): String? {
        return offerSettingDao.getSetting(offerId, key)?.value
    }

    override suspend fun getSettingsForOffers(offerIds: List<UUID>): Map<UUID, List<OfferSetting>> {
        return offerSettingDao.getSettingsForOffers(offerIds)
            .map { it.toDomain() }
            .groupBy { it.offerId }
    }

    override suspend fun getSettingsByKeyForOffers(offerIds: List<UUID>, key: OfferSettingKey): Map<UUID, OfferSetting> {
        return offerSettingDao.getSettingsByKeyForOffers(offerIds, key)
            .map { it.toDomain() }
            .associateBy { it.offerId }
    }
} 