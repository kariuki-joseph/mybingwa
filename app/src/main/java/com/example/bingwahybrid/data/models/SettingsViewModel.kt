package com.example.bingwahybrid.data.models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.enums.SettingKey
import com.example.bingwahybrid.data.repository.SettingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingRepository: SettingRepository
): ViewModel() {
    fun saveSetting(key: SettingKey, value: String) {
        viewModelScope.launch {
            settingRepository.setSetting(key, value)
        }
    }

    fun loadSetting(key: SettingKey, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val value = settingRepository.getSetting(key)
            onResult(value)
        }
    }
}