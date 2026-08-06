package com.onebingwa.app.domain.statistics.repository

import com.onebingwa.app.domain.model.CommissionRate

interface CommissionRateRepository {
    suspend fun refreshCommissionRates()

    suspend fun getCommissionRates(): List<CommissionRate>

    suspend fun getCommissionRateForAmount(amount: Int): Double
}