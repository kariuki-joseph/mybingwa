package com.onebingwa.app.domain.usecase

import com.onebingwa.app.domain.statistics.repository.CommissionRateRepository
import javax.inject.Inject

class RefreshCommissionRatesUseCase @Inject constructor(
    private val commissionRateRepository: CommissionRateRepository
) {
    suspend operator fun invoke() {
        return commissionRateRepository.refreshCommissionRates()
    }
}