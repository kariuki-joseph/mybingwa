package com.example.bingwahybrid.domain.statistics.repository

import com.example.bingwahybrid.domain.model.CommissionRate

interface CommissionRateRepository {
    suspend fun refreshCommissionRates()

    suspend fun getCommissionRates(): List<CommissionRate>

    suspend fun getCommissionRateForAmount(amount: Int): Double
}