package com.example.bingwahybrid.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.bingwahybrid.data.local.entity.AgentCommissionEntity

@Dao
interface AgentCommissionDao {
    @Insert
    suspend fun insertCommission(commission: AgentCommissionEntity)

    @Query("SELECT * FROM agent_commissions")
    suspend fun getAllCommissions(): List<AgentCommissionEntity>

    @Query("SELECT * FROM agent_commissions WHERE time BETWEEN :startTime AND :endTime")
    suspend fun getCommissionBetween(startTime: Long, endTime: Long): List<AgentCommissionEntity>
}