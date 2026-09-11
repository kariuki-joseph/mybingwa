package com.onebingwa.app.offers.infrastructure.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.onebingwa.app.offers.infrastructure.entity.OfferSettingEntity
import com.onebingwa.app.domain.enums.OfferSettingKey
import java.util.UUID

@Dao
interface OfferSettingDao {
    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insert(setting: OfferSettingEntity)

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertAll(settings: List<OfferSettingEntity>)

    @Update
    suspend fun update(setting: OfferSettingEntity)

    @Query("SELECT * FROM offer_settings WHERE namespace = :namespace AND offerId = :offerId")
    suspend fun getSettingsForOffer(namespace: String, offerId: UUID): List<OfferSettingEntity>

    @Query("SELECT * FROM offer_settings WHERE namespace = :namespace AND offerId = :offerId AND `key` = :key")
    suspend fun getSetting(namespace: String, offerId: UUID, key: OfferSettingKey): OfferSettingEntity?

    @Query("DELETE FROM offer_settings WHERE namespace = :namespace AND offerId = :offerId")
    suspend fun deleteSettingsForOffer(namespace: String, offerId: UUID)

    @Query("DELETE FROM offer_settings WHERE namespace = :namespace AND offerId = :offerId AND `key` = :key")
    suspend fun deleteSetting(namespace: String, offerId: UUID, key: OfferSettingKey)

    @Query("SELECT * FROM offer_settings WHERE namespace = :namespace")
    suspend fun getSettingsByNamespace(namespace: String): List<OfferSettingEntity>

    @Query("DELETE FROM offer_settings WHERE namespace = :namespace")
    suspend fun deleteByNamespace(namespace: String)
}
