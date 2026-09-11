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

    @Query("SELECT * FROM offers WHERE namespace = :namespace")
    fun getOffersFlow(namespace: String): Flow<List<OfferEntity>>

    @Query("SELECT * FROM offers WHERE namespace = :namespace AND price = :price LIMIT 1")
    suspend fun getOfferByPrice(namespace: String, price: Int): OfferEntity?

    @Query("SELECT * FROM offers WHERE namespace = :namespace AND id = :id")
    suspend fun getOffer(namespace: String, id: UUID): OfferEntity?

    @Query("SELECT * FROM offers WHERE namespace = :namespace AND isDirty = 1")
    suspend fun getDirtyOffers(namespace: String): List<OfferEntity>

    @Query("SELECT * FROM offers WHERE isDirty = 1")
    suspend fun getDirtyOffers(): List<OfferEntity>

    @Query("DELETE FROM offers WHERE namespace = :namespace AND id = :id")
    suspend fun deleteOffer(namespace: String, id: UUID)

    @Query("SELECT * FROM offers WHERE namespace = :namespace")
    suspend fun getOffersByNamespace(namespace: String): List<OfferEntity>

    @Query("DELETE FROM offers WHERE namespace = :namespace")
    suspend fun deleteByNamespace(namespace: String)

    @Query("DELETE FROM offers")
    suspend fun deleteAllOffers()

    @Update
    suspend fun update(offer: OfferEntity): Int

    @Query("UPDATE offers SET isDirty = 0 WHERE namespace = :namespace AND id = :id")
    suspend fun markAsClean(namespace: String, id: UUID)
}
