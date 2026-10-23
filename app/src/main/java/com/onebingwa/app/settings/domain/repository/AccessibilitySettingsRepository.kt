package com.onebingwa.app.settings.domain.repository

import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface AccessibilitySettingsRepository {
    val isAccessibilityServiceEnabled: StateFlow<Boolean>
    val openAccessibilitySettingsFlow: SharedFlow<Unit>
    val accessibilityServiceConnectedFlow: SharedFlow<Unit>
    val accessibilityStatusFlow: SharedFlow<Boolean>
    val accessibilityStatusRequestFlow: SharedFlow<Unit>
    suspend fun requestOpenAccessibilitySettings()
    suspend fun notifyAccessibilityServiceConnected()
    suspend fun requestAccessibilityStatus()
    suspend fun postAccessibilityServiceStatus(isActive: Boolean)
}