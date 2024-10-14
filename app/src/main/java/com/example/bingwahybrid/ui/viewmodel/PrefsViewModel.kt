package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.enums.SettingKey
import com.example.bingwahybrid.data.repository.PrefsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PreferencesViewModel @Inject constructor(
    private val prefsRepository: PrefsRepository
): ViewModel() {
    fun saveSetting(key: SettingKey, value: String) {
        viewModelScope.launch {
            prefsRepository.setSetting(key, value)
        }
    }

    fun loadSetting(key: SettingKey, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val value = prefsRepository.getSetting(key)
            onResult(value)
        }
    }
}