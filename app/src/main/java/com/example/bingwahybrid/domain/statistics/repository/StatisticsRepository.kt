package com.example.bingwahybrid.domain.statistics.repository

import kotlinx.coroutines.flow.Flow

interface StatisticsRepository {
    fun getAirtimeUsedToday(): Flow<Double?>
    suspend fun addAirtimeUsedToday(amount: Double)
}