package com.onebingwa.app.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onebingwa.app.settings.application.SettingsFacade
import com.onebingwa.app.domain.enums.ProcessingMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccessibilityInfoViewModel @Inject constructor(
    private val settingsFacade: SettingsFacade,
) : ViewModel() {

    val isAccessibilityEnabled: StateFlow<Boolean> = settingsFacade.isAccessibilityServiceEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    init {
        viewModelScope.launch(Dispatchers.IO) {
            settingsFacade.refreshAccessibilityStatus()
        }
    }

    fun openAccessibilitySettings() {
        viewModelScope.launch(Dispatchers.IO) {
            settingsFacade.requestOpenAccessibilitySettings()
        }
    }

    fun refreshStatus() {
        viewModelScope.launch(Dispatchers.IO) {
            settingsFacade.refreshAccessibilityStatus()
        }
    }

    fun onAccessibilityEnabled() {
        viewModelScope.launch(Dispatchers.IO) {
            settingsFacade.setProcessingMode(ProcessingMode.ADVANCED)
        }
    }
}
