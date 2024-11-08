package com.example.bingwahybrid.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.bingwahybrid.data.local.entity.SubscriptionEntity
import java.util.UUID

@Dao
interface SubscriptionDao {
    @Insert
    suspend fun insert(subscription: SubscriptionEntity)

    @Query("SELECT * FROM subscriptions")
    suspend fun getAllSubscriptions(): List<SubscriptionEntity>

    @Query("SELECT * FROM subscriptions WHERE id = :id")
    suspend fun getSubscriptionById(id: UUID): SubscriptionEntity?

    @Query("SELECT * FROM subscriptions WHERE isSubscribed = 1")
    suspend fun getActiveSubscription(): SubscriptionEntity?

    @Query("UPDATE subscriptions SET name = :name, description = :description, price = :price WHERE id = :id")
    suspend fun updateSubscriptionDetails(id: UUID, name: String, description: String, price: Int)

    @Query("UPDATE subscriptions SET isSubscribed = :isSubscribed WHERE id = :id")
    suspend fun updateSubscriptionStatus(id: UUID, isSubscribed: Boolean)

    @Query("UPDATE subscriptions SET expiryTime = :expiryTime WHERE id = :id")
    suspend fun updateSubscriptionExpiryTime(id: UUID, expiryTime: Long)
}