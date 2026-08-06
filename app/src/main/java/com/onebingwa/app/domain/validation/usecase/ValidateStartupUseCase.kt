package com.onebingwa.app.domain.validation.usecase

import com.onebingwa.app.domain.settings.repository.DeviceSettingsRepository
import com.onebingwa.app.domain.security.repository.TokenRepository
import com.onebingwa.app.domain.utils.Responses
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

class ValidateStartupUseCase @Inject constructor(
    private val deviceSettingsRepository: DeviceSettingsRepository,
    private val tokenRepository: TokenRepository,
) {
    suspend operator fun invoke() {
        validateDeviceTime()
        validateAccessToken()
    }

    private fun validateDeviceTime() {
        if (!deviceSettingsRepository.isAutoTimeEnabled()) {
            throw Exception(Responses.AUTOMATIC_TIME_DISABLED)
        }
    }

    private suspend fun validateAccessToken() {
        tokenRepository.validateAccessToken()
    }
}