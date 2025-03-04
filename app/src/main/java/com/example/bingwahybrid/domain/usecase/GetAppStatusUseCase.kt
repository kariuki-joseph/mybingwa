package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.repository.SettingsRepository
import javax.inject.Inject

class GetAppStatusUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Boolean {
        return settingsRepository.isAppActive()
    }
}