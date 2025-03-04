package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.repository.SettingsRepository
import javax.inject.Inject

class DeactivateAppUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke() {
        settingsRepository.setAppActive(false)
    }
}