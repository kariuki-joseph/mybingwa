package com.example.bingwahybrid.data.offers.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.bingwahybrid.data.offers.entity.OfferSettingEntity
import com.example.bingwahybrid.domain.enums.OfferSettingKey
import java.util.UUID

@Dao
interface OfferSettingDao {
    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insert(setting: OfferSettingEntity)

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertAll(settings: List<OfferSettingEntity>)

    @Update
    suspend fun update(setting: OfferSettingEntity)

    @Query("SELECT * FROM offer_settings WHERE offerId = :offerId")
    suspend fun getSettingsForOffer(offerId: UUID): List<OfferSettingEntity>

    @Query("SELECT * FROM offer_settings WHERE offerId = :offerId AND `key` = :key")
    suspend fun getSetting(offerId: UUID, key: OfferSettingKey): OfferSettingEntity?

    @Query("DELETE FROM offer_settings WHERE offerId = :offerId")
    suspend fun deleteSettingsForOffer(offerId: UUID)

    @Query("DELETE FROM offer_settings WHERE offerId = :offerId AND `key` = :key")
    suspend fun deleteSetting(offerId: UUID, key: OfferSettingKey)

    @Query("SELECT * FROM offer_settings WHERE offerId IN (:offerIds)")
    suspend fun getSettingsForOffers(offerIds: List<UUID>): List<OfferSettingEntity>

    @Query("SELECT * FROM offer_settings WHERE offerId IN (:offerIds) AND `key` = :key")
    suspend fun getSettingsByKeyForOffers(offerIds: List<UUID>, key: OfferSettingKey): List<OfferSettingEntity>
}