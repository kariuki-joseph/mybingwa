package com.example.bingwahybrid.domain.engine.validation

import com.example.bingwahybrid.domain.engine.validation.enums.ValidationResult
import com.example.bingwahybrid.domain.enums.ProcessingMode
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.settings.repository.AccessibilityRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdvancedModeValidator @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val accessibilityRepository: AccessibilityRepository
) : TransactionValidator {

    override suspend fun validate(transaction: Transaction): ValidationResult {
        val isAdvanced = settingsRepository.processingMode.value == ProcessingMode.ADVANCED
        val isAccessibilityEnabled = accessibilityRepository.isAccessibilityServiceEnabled.value

        return if (isAdvanced && !isAccessibilityEnabled) {
            ValidationResult.Failure(
                TransactionStatus.FAILED,
                "Failed. Advanced Mode requires Accessibility service to be enabled. Please enable it in phone's settings then retry"
            )
        } else ValidationResult.Success
    }
}