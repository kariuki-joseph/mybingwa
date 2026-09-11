package com.onebingwa.app.domain.validation.usecase

import com.onebingwa.app.domain.settings.repository.DeviceSettingsRepository
import com.onebingwa.app.domain.utils.Responses
import javax.inject.Inject

class ValidateStartupUseCase @Inject constructor(
    private val deviceSettingsRepository: DeviceSettingsRepository,
) {
    operator fun invoke() {
        validateDeviceTime()
    }

    private fun validateDeviceTime() {
        if (!deviceSettingsRepository.isAutoTimeEnabled()) {
            throw Exception(Responses.AUTOMATIC_TIME_DISABLED)
        }
    }
}
