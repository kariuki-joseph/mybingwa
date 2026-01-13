package com.example.bingwahybrid.data.engagebot.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.bingwahybrid.data.engagebot.entities.EngageBotEntity

@Dao
interface EngageBotDao {
    @Query("SELECT * FROM engage_bot WHERE id = 0 LIMIT 1")
    suspend fun getEngageBot(): EngageBotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: EngageBotEntity)
}