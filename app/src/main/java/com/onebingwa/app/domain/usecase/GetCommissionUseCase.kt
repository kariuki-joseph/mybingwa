package com.onebingwa.app.domain.usecase

import com.onebingwa.app.domain.statistics.repository.CommissionRateRepository
import javax.inject.Inject
import kotlin.math.roundToInt

class GetCommissionUseCase @Inject constructor(
    private val commissionRateRepository: CommissionRateRepository
) {
    suspend operator fun invoke(amount: Int): Int{
        return (commissionRateRepository.getCommissionRateForAmount(amount) * amount).roundToInt()
    }
}