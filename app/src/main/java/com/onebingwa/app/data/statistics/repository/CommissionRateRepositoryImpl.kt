package com.onebingwa.app.data.statistics.repository

import android.util.Log
import com.onebingwa.app.data.local.dao.CommissionRateDao
import com.onebingwa.app.data.auth.mappers.toEntity
import com.onebingwa.app.data.features.mappers.toDomain
import com.onebingwa.app.data.devices.mappers.toDomain
import com.onebingwa.app.data.auth.mappers.toDomain
import com.onebingwa.app.data.mappers.toDomain
import com.onebingwa.app.data.mappers.toEntity
import com.onebingwa.app.offers.infrastructure.mapper.toDomain
import com.onebingwa.app.offers.infrastructure.mapper.toEntity
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.domain.model.CommissionRate
import com.onebingwa.app.domain.statistics.repository.CommissionRateRepository

private const val TAG = "CommissionRatRepositoryImpl"

class CommissionRateRepositoryImpl(
    private val commissionRateDao: CommissionRateDao,
    private val apiService: ApiService,
) : CommissionRateRepository {
    override suspend fun refreshCommissionRates() {
        try {
            val response = apiService.getCommissionRates()
            if (!response.isSuccessful) {
                throw Exception("Error getting commission rates")
            }
            if (response.body() != null && response.body()?.success == false) {
                throw Exception(response.body()?.message)
            }

            response.body()?.data?.let { rates ->
                val dbRates = commissionRateDao.getAllRates()

                val ratesToDelete = dbRates.filter { dbRate ->
                    !rates.any { apiRate -> apiRate.toEntity().id == dbRate.id }
                }

                ratesToDelete.forEach { dbRate ->
                    commissionRateDao.deleteCommissionRate(dbRate)
                    Log.d(TAG, "Deleted commission rate with ID: ${dbRate.id}")
                }

                rates.forEach { apiRate ->
                    val dbRate = commissionRateDao.getRateById(apiRate.toEntity().id)
                    if (dbRate == null) {
                        commissionRateDao.insertCommissionRate(apiRate.toEntity())
                        return
                    }
                    if (shouldUpdateRates(apiRate.toEntity().updatedAt, dbRate.updatedAt)) {
                        commissionRateDao.updateCommissionRate(apiRate.toEntity())
                        Log.d(TAG, "Updated commission rate with ID: ${apiRate.id}")
                    }
                }
            }

        } catch (e: Exception) {
            Log.d(TAG, e.toString())
            throw e
        }
    }

    override suspend fun getCommissionRates(): List<CommissionRate> {
        return commissionRateDao.getAllRates().map { it.toDomain() }
    }

    override suspend fun getCommissionRateForAmount(amount: Int): Double {
        return commissionRateDao.getRateForAmount(amount) ?: 0.0
    }

    private fun shouldUpdateRates(apiUpdatedAt: Long, dbUpdatedAt: Long): Boolean {
        return apiUpdatedAt > dbUpdatedAt
    }

}