package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.local.dao.OfferSettingDao
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.domain.enums.OfferSettingKey
import com.example.bingwahybrid.domain.model.OfferSetting
import com.example.bingwahybrid.domain.repository.OfferSettingRepository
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
} 