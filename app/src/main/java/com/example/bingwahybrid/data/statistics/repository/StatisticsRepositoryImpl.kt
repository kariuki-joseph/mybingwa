package com.example.bingwahybrid.data.statistics.repository

import com.example.bingwahybrid.data.statistics.dao.StatisticsDao
import com.example.bingwahybrid.data.statistics.entity.StatisticsEntity
import com.example.bingwahybrid.domain.statistics.enums.StatisticsType
import com.example.bingwahybrid.domain.statistics.repository.StatisticsRepository
import com.example.bingwahybrid.domain.utils.todayRange
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

private const val TAG = "StatisticsRepositoryImpl"

class StatisticsRepositoryImpl @Inject constructor(
    private val statisticsDao: StatisticsDao,
) : StatisticsRepository {

    override fun getAirtimeUsedToday(): Flow<Double?> {
        val (startTime, endTime) = todayRange()
        return statisticsDao.getTotalValueByType(
            type = StatisticsType.AIRTIME_USED,
            startTime = startTime,
            endTime = endTime
        )
    }

    override suspend fun addAirtimeUsedToday(amount: Double) {
        val statistics = StatisticsEntity(
            type = StatisticsType.AIRTIME_USED,
            value = amount,
            timestamp = System.currentTimeMillis()
        )
        statisticsDao.insert(statistics)
    }
}