package com.onebingwa.app.offers.infrastructure.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.onebingwa.app.offers.infrastructure.entity.OfferEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface OfferDao {
    @Insert
    suspend fun insert(offer: OfferEntity)

    @Insert
    suspend fun insertAll(offers: List<OfferEntity>)

    @Query("SELECT * FROM offers")
    suspend fun getAllOffers(): List<OfferEntity>

    @Query("SELECT * FROM offers")
    fun getOffersFlow(): Flow<List<OfferEntity>>

    @Query("SELECT * FROM offers WHERE price = :price")
    suspend fun getOfferByPrice(price: Int): OfferEntity?

    @Query("SELECT * FROM offers WHERE id = :id")
    suspend fun getOfferById(id: UUID): OfferEntity?

    @Query("SELECT * FROM offers WHERE isDirty = 1")
    suspend fun getDirtyOffers(): List<OfferEntity>

    @Query("DELETE FROM offers WHERE id = :id")
    suspend fun deleteOfferById(id: UUID)

    @Update
    suspend fun update(offer: OfferEntity): Int

    @Query("UPDATE offers SET isDirty = 0 WHERE id = :id")
    suspend fun markAsClean(id: UUID)
}