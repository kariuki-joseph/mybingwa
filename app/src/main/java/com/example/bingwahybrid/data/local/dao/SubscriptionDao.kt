package com.example.bingwahybrid.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.bingwahybrid.data.local.entity.SubscriptionEntity
import com.example.bingwahybrid.domain.model.Subscription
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

    @Update
    suspend fun update(subscription: SubscriptionEntity)

    @Query("UPDATE subscriptions SET isSubscribed = 0 WHERE isSubscribed = 1")
    suspend fun removeSubscription()

    @Query("DELETE FROM subscriptions WHERE 1")
    suspend fun deleteAllSubscriptions()
}