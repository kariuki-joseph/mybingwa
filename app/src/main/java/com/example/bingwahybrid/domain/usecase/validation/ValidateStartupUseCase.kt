package com.example.bingwahybrid.domain.usecase.validation

import com.example.bingwahybrid.domain.repository.DeviceSettingsRepository
import com.example.bingwahybrid.domain.model.AppStartupContext
import com.example.bingwahybrid.domain.validation.ValidationChainFactory
import javax.inject.Inject

class ValidateStartupUseCase @Inject constructor(
    private val deviceSettingsRepository: DeviceSettingsRepository,
    private val validationChainFactory: ValidationChainFactory,
) {
    operator fun invoke() {
        val context = AppStartupContext(
            isAutoTimeEnabled = deviceSettingsRepository.isAutoTimeEnabled(),
            isInternetAvailable = deviceSettingsRepository.isInternetAvailable(),
        )

        val validationChain = validationChainFactory.buildChain()
        validationChain?.handle(context)
    }
}