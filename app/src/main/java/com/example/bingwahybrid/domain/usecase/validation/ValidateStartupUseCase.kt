package com.example.bingwahybrid.domain.usecase.validation

import com.example.bingwahybrid.domain.repository.DeviceSettingsRepository
import com.example.bingwahybrid.domain.model.AppStartupContext
import com.example.bingwahybrid.domain.validation.AppStartupCheckHandler
import com.example.bingwahybrid.domain.validation.DeviceTimeAutoCheck
import javax.inject.Inject

class ValidateStartupUseCase @Inject constructor(
    private val deviceSettingsRepository: DeviceSettingsRepository,
) {
    operator fun invoke() {
        val context = AppStartupContext(
            isAutoTimeEnabled = deviceSettingsRepository.isAutoTimeEnabled(),
            isInternetAvailable = deviceSettingsRepository.isInternetAvailable(),
        )

        val validationChain = buildValidationChain(
            listOf(
                DeviceTimeAutoCheck::class.java
            )
        )

        validationChain?.handle(context)
    }

    private fun buildValidationChain(classes: List<Class<out AppStartupCheckHandler>>): AppStartupCheckHandler? {
        var nextHandler: AppStartupCheckHandler? = null

        for (clazz in classes.reversed()) {
            nextHandler = clazz.getConstructor(AppStartupCheckHandler::class.java)
                .newInstance(nextHandler)
        }

        return nextHandler
    }
}