package com.onebingwa.app.applifecycle.domain.usecase

import com.onebingwa.app.domain.utils.Responses
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ValidateStartupUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke() {
        validateDeviceTime()
    }

    private fun validateDeviceTime() {
        if (!settingsRepository.isAutoTimeEnabled()) {
            throw Exception(Responses.AUTOMATIC_TIME_DISABLED)
        }
    }
}
