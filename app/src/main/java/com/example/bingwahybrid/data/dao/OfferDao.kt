package com.example.bingwahybrid.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.bingwahybrid.data.models.Offer

@Dao
interface OfferDao {
    @Insert
    suspend fun insert(offer: Offer)

    @Insert
    suspend fun insertAll(offers: List<Offer>)

    @Query("SELECT * FROM offers")
    suspend fun getAllOffers(): List<Offer>

    @Query("SELECT * FROM offers WHERE id = :id")
    suspend fun getOfferById(id: Int): Offer?

    @Query("DELETE FROM offers WHERE id = :id")
    suspend fun deleteOfferById(id: Int)

    @Query("UPDATE offers SET ussdCode = :ussdCode, name = :offerName, price = :price, validity = :validity WHERE id = :id")
    suspend fun update(id: Int, ussdCode: String, offerName: String, price: Int, validity: String)
}