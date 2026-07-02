package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.statistics.repository.CommissionRateRepository
import javax.inject.Inject

class RefreshCommissionRatesUseCase @Inject constructor(
    private val commissionRateRepository: CommissionRateRepository
) {
    suspend operator fun invoke() {
        return commissionRateRepository.refreshCommissionRates()
    }
}