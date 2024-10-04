package com.example.bingwahybrid.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.bingwahybrid.data.models.OfferEntity

@Dao
interface OfferDao {
    @Insert
    suspend fun insert(offer: OfferEntity)

    @Insert
    suspend fun insertAll(offers: List<OfferEntity>)

    @Query("SELECT * FROM offers")
    suspend fun getAllOffers(): List<OfferEntity>

    @Query("SELECT * FROM offers WHERE id = :id")
    suspend fun getOfferById(id: Int): OfferEntity?

    @Query("DELETE FROM offers WHERE id = :id")
    suspend fun deleteOfferById(id: Int)

    @Query("UPDATE offers SET ussdCode = :ussdCode, name = :offerName, price = :price, validity = :validity WHERE id = :id")
    suspend fun update(id: Int, ussdCode: String, offerName: String, price: Int, validity: String)
}