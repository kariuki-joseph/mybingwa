package com.example.bingwahybrid.presentation.settings.autosave.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AutoSaveContactsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _isAutoSaveEnabled = MutableStateFlow(false)
    val isAutoSaveEnabled: StateFlow<Boolean> = _isAutoSaveEnabled.asStateFlow()

    private val _autoSaveContactsSuffix = MutableStateFlow("Bingwa")
    val autoSaveContactsSuffix: StateFlow<String> = _autoSaveContactsSuffix.asStateFlow()

    private val _snackBarMessage = MutableStateFlow<String?>(null)
    val snackBarMessage: StateFlow<String?> = _snackBarMessage

    init {
        loadAutoSaveSettings()
    }

    private fun loadAutoSaveSettings() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val isEnabled =
                    settingsRepository.getSetting(AppSetting.AUTO_SAVE_CONTACTS).toBoolean()
                _isAutoSaveEnabled.value = isEnabled

                val suffix = settingsRepository.getSetting(AppSetting.AUTO_SAVE_CONTACTS_SUFFIX)
                    .trim()
                    .ifBlank { "Bingwa" }
                _autoSaveContactsSuffix.value = suffix
            } catch (e: Exception) {
                _snackBarMessage.value = e.message
            }
        }
    }

    fun updateAutoSaveEnabled(isEnabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                settingsRepository.saveSetting(AppSetting.AUTO_SAVE_CONTACTS, isEnabled.toString())
                _isAutoSaveEnabled.value = isEnabled
            } catch (e: Exception) {
                _snackBarMessage.value = e.message
            }
        }
    }

    fun saveAutoSaveContactsSuffix(rawSuffix: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val suffix = rawSuffix.trim().ifBlank { "Bingwa" }
                settingsRepository.saveSetting(AppSetting.AUTO_SAVE_CONTACTS_SUFFIX, suffix)
                _autoSaveContactsSuffix.value = suffix
            } catch (e: Exception) {
                _snackBarMessage.value = e.message
            }
        }
    }

    fun resetSnackbarMessage() {
        _snackBarMessage.value = null
    }
}

