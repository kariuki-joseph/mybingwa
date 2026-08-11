package com.onebingwa.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onebingwa.app.application.settings.SettingsFacade
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.enums.ProcessingMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsFacade: SettingsFacade,
) : ViewModel() {

    private val _useSim2 = MutableStateFlow(false)
    val useSim2: StateFlow<Boolean> = _useSim2.asStateFlow()

    private val _processMpesa = MutableStateFlow(true)
    val processMpesa: StateFlow<Boolean> = _processMpesa.asStateFlow()

    private val _processTill = MutableStateFlow(true)
    val processTill: StateFlow<Boolean> = _processTill.asStateFlow()

    private val _processPaybill = MutableStateFlow(true)
    val processPaybill: StateFlow<Boolean> = _processPaybill.asStateFlow()

    private val _receiveFromSim1 = MutableStateFlow(true)
    val receiveFromSim1: StateFlow<Boolean> = _receiveFromSim1.asStateFlow()

    private val _receiveFromSim2 = MutableStateFlow(true)
    val receiveFromSim2: StateFlow<Boolean> = _receiveFromSim2.asStateFlow()

    val processingMode: StateFlow<ProcessingMode> = settingsFacade.processingMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProcessingMode.EXPRESS)

    val isAccessibilityEnabled: StateFlow<Boolean> = settingsFacade.isAccessibilityServiceEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _needsAccessibilityGuide = MutableStateFlow(false)
    val needsAccessibilityGuide: StateFlow<Boolean> = _needsAccessibilityGuide.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _useSim2.value =
                    settingsFacade.getSetting(AppSetting.DIAL_USSD_VIA_SIM_2).toBoolean()
                _processMpesa.value =
                    settingsFacade.getSetting(AppSetting.PROCESS_MPESA_MESSAGES).toBoolean()
                _processTill.value =
                    settingsFacade.getSetting(AppSetting.PROCESS_TILL_MESSAGES).toBoolean()
                _processPaybill.value =
                    settingsFacade.getSetting(AppSetting.PROCESS_PAY_BILL_MESSAGES).toBoolean()
                _receiveFromSim1.value =
                    settingsFacade.getSetting(AppSetting.RECEIVE_PAYMENTS_VIA_SIM_1).toBoolean()
                _receiveFromSim2.value =
                    settingsFacade.getSetting(AppSetting.RECEIVE_PAYMENTS_VIA_SIM_2).toBoolean()
                settingsFacade.getProcessingMode()
                settingsFacade.refreshAccessibilityStatus()
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to load settings"
            }
        }
    }

    fun selectUssdSim(simSlot: Int) {
        if (simSlot !in 1..2) return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (simSlot == 2) {
                    settingsFacade.updateSetting(AppSetting.DIAL_USSD_VIA_SIM_2, true)
                    _useSim2.value = true
                } else {
                    settingsFacade.updateSetting(AppSetting.DIAL_USSD_VIA_SIM_1, true)
                    _useSim2.value = false
                }
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to update SIM"
            }
        }
    }

    fun setProcessMpesa(enabled: Boolean) {
        updateBooleanSetting(AppSetting.PROCESS_MPESA_MESSAGES, enabled) { _processMpesa.value = it }
    }

    fun setProcessTill(enabled: Boolean) {
        updateBooleanSetting(AppSetting.PROCESS_TILL_MESSAGES, enabled) { _processTill.value = it }
    }

    fun setProcessPaybill(enabled: Boolean) {
        updateBooleanSetting(AppSetting.PROCESS_PAY_BILL_MESSAGES, enabled) {
            _processPaybill.value = it
        }
    }

    fun setReceiveFromSim1(enabled: Boolean) {
        updateBooleanSetting(AppSetting.RECEIVE_PAYMENTS_VIA_SIM_1, enabled) {
            _receiveFromSim1.value = it
        }
    }

    fun setReceiveFromSim2(enabled: Boolean) {
        updateBooleanSetting(AppSetting.RECEIVE_PAYMENTS_VIA_SIM_2, enabled) {
            _receiveFromSim2.value = it
        }
    }

    fun selectProcessingMode(mode: ProcessingMode) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                settingsFacade.refreshAccessibilityStatus()
                delay(300)
                if (mode == ProcessingMode.ADVANCED &&
                    !settingsFacade.isAccessibilityServiceEnabled.value
                ) {
                    _needsAccessibilityGuide.value = true
                    return@launch
                }
                settingsFacade.setProcessingMode(mode)
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to update processing mode"
            }
        }
    }

    fun consumeAccessibilityGuide() {
        _needsAccessibilityGuide.value = false
    }

    fun clearMessage() {
        _message.value = null
    }

    private fun updateBooleanSetting(
        setting: AppSetting,
        enabled: Boolean,
        applyLocal: (Boolean) -> Unit,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                settingsFacade.updateSetting(setting, enabled)
                applyLocal(enabled)
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to update setting"
            }
        }
    }
}
