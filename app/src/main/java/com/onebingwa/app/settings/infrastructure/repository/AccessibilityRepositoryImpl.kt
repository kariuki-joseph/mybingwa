package com.onebingwa.app.settings.infrastructure.repository

import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.settings.domain.repository.AccessibilityRepository
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccessibilityRepositoryImpl @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : AccessibilityRepository {
    private val _isAccessibilityServiceEnabled = MutableStateFlow(false)
    override val isAccessibilityServiceEnabled: StateFlow<Boolean> =
        _isAccessibilityServiceEnabled.asStateFlow()

    private val _openAccessibilitySettingsFlow = MutableSharedFlow<Unit>()
    override val openAccessibilitySettingsFlow: SharedFlow<Unit> =
        _openAccessibilitySettingsFlow.asSharedFlow()

    private val _accessibilityServiceConnectedFlow = MutableSharedFlow<Unit>()
    override val accessibilityServiceConnectedFlow: SharedFlow<Unit> =
        _accessibilityServiceConnectedFlow.asSharedFlow()

    private val _accessibilityStatusFlow = MutableSharedFlow<Boolean>(replay = 1)
    override val accessibilityStatusFlow: SharedFlow<Boolean> =
        _accessibilityStatusFlow.asSharedFlow()

    private val _accessibilityStatusRequestFlow = MutableSharedFlow<Unit>()
    override val accessibilityStatusRequestFlow: SharedFlow<Unit> =
        _accessibilityStatusRequestFlow.asSharedFlow()

    override suspend fun requestOpenAccessibilitySettings() {
        _openAccessibilitySettingsFlow.emit(Unit)
    }

    override suspend fun notifyAccessibilityServiceConnected() {
        _accessibilityServiceConnectedFlow.emit(Unit)
    }

    override suspend fun requestAccessibilityStatus() {
        _accessibilityStatusRequestFlow.emit(Unit)
    }

    override suspend fun postAccessibilityServiceStatus(isActive: Boolean) {
        _accessibilityStatusFlow.emit(isActive)
        _isAccessibilityServiceEnabled.value = isActive

        settingsRepository.setProcessingMode(
            if (isActive) ProcessingMode.ADVANCED else ProcessingMode.EXPRESS,
        )
    }
}