package com.onebingwa.app.transactions.engine.validation

import com.onebingwa.app.transactions.engine.validation.enums.ValidationResult
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.settings.domain.repository.AccessibilitySettingsRepository
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdvancedModeValidator @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val accessibilitySettingsRepository: AccessibilitySettingsRepository
) : TransactionValidator {

    override suspend fun validate(transaction: Transaction): ValidationResult {
        val isAdvanced = settingsRepository.processingMode.value == ProcessingMode.ADVANCED
        val isAccessibilityEnabled = accessibilitySettingsRepository.isAccessibilityServiceEnabled.value

        return if (isAdvanced && !isAccessibilityEnabled) {
            ValidationResult.Failure(
                TransactionStatus.FAILED,
                "Failed. Advanced Mode requires Accessibility service to be enabled. Please enable it in phone's settings then retry"
            )
        } else ValidationResult.Success
    }
}