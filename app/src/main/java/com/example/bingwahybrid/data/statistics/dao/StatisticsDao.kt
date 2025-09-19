package com.example.bingwahybrid.data.statistics.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.bingwahybrid.data.statistics.entity.StatisticsEntity
import com.example.bingwahybrid.domain.statistics.enums.StatisticsType
import kotlinx.coroutines.flow.Flow

@Dao
interface StatisticsDao {
    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insert(statistics: StatisticsEntity)

    @Query("SELECT SUM(value) FROM statistics WHERE type = :type AND timestamp BETWEEN :startTime AND :endTime")
    fun getTotalValueByType(type: StatisticsType, startTime: Long, endTime: Long): Flow<Double?>
}