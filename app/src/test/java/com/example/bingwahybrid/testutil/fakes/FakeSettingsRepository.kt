package com.example.bingwahybrid.testutil.fakes

import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.ProcessingMode
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeSettingsRepository : SettingsRepository {
    private val values = mutableMapOf<AppSetting, String>()
    private val _processingMode = MutableStateFlow(ProcessingMode.HYBRID)
    private val _hybridPortalActive = MutableStateFlow(false)

    override val processingMode: StateFlow<ProcessingMode> = _processingMode.asStateFlow()
    override val hybridPortalActive: StateFlow<Boolean> = _hybridPortalActive.asStateFlow()

    fun reset() {
        values.clear()
        _processingMode.value = ProcessingMode.HYBRID
        _hybridPortalActive.value = false
    }

    fun set(setting: AppSetting, value: String) {
        values[setting] = value
    }

    fun enableSim1() {
        set(AppSetting.RECEIVE_PAYMENTS_VIA_SIM_1, "true")
        set(AppSetting.RECEIVE_PAYMENTS_VIA_SIM_2, "false")
    }

    fun enableMpesaProcessing() {
        set(AppSetting.PROCESS_MPESA_MESSAGES, "true")
    }

    override suspend fun saveSetting(setting: AppSetting, value: String) {
        values[setting] = value
    }

    override suspend fun getSetting(setting: AppSetting): String = values[setting] ?: "false"

    override suspend fun setOnBoardingCompleted() {
        set(AppSetting.DB_INITIALIZED, "true")
    }

    override suspend fun isOnBoardingCompleted(): Boolean =
        getSetting(AppSetting.DB_INITIALIZED).toBoolean()

    override suspend fun getProcessingMode(): ProcessingMode = _processingMode.value

    override suspend fun setProcessingMode(processingMode: ProcessingMode) {
        _processingMode.value = processingMode
    }
}
