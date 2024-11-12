package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.repository.PrefsRepository
import javax.inject.Inject

class GetAppStatusUseCase @Inject constructor(
    private val prefsRepository: PrefsRepository,
) {
    suspend operator fun invoke(): Boolean {
        return prefsRepository.isAppActive()
    }
}