package com.example.bingwahybrid.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.bingwahybrid.data.models.Offer

@Dao
interface OfferDao {
    @Insert
    suspend fun insertAll(offers: List<Offer>)

    @Query("SELECT * FROM offers")
    suspend fun getAllOffers(): List<Offer>

    @Query("SELECT * FROM offers WHERE price = :price")
    suspend fun getOfferByPrice(price: Int): Offer?
}