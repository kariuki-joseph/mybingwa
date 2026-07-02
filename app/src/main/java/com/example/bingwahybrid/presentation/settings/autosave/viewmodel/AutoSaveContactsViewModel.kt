package com.example.bingwahybrid.presentation.settings.autosave.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.contacts.PhonebookSyncMode
import com.example.bingwahybrid.domain.contacts.usecase.SyncPhonebookContactsUseCase
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.infrastructure.contacts.PhonebookContactsSyncCoordinator
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AutoSaveContactsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val syncPhonebookContactsUseCase: SyncPhonebookContactsUseCase,
    private val phonebookContactsSyncCoordinator: PhonebookContactsSyncCoordinator,
    @ApplicationContext private val appContext: Context,
) : ViewModel() {

    private val _isAutoSaveEnabled = MutableStateFlow(false)
    val isAutoSaveEnabled: StateFlow<Boolean> = _isAutoSaveEnabled.asStateFlow()

    private val _autoSaveContactsSuffix = MutableStateFlow("Bingwa")
    val autoSaveContactsSuffix: StateFlow<String> = _autoSaveContactsSuffix.asStateFlow()

    private val _snackBarMessage = MutableStateFlow<String?>(null)
    val snackBarMessage: StateFlow<String?> = _snackBarMessage.asStateFlow()

    private val _isPhonebookRefreshRunning = MutableStateFlow(false)
    val isPhonebookRefreshRunning: StateFlow<Boolean> = _isPhonebookRefreshRunning.asStateFlow()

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
                if (isEnabled) {
                    phonebookContactsSyncCoordinator.refreshRegistration()
                }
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

    /**
     * Manual refresh: same delta path as reactive sync—only new or changed contacts (ledger hash),
     * does not clear the ledger.
     */
    fun refreshPhonebookContacts() {
        viewModelScope.launch(Dispatchers.IO) {
            if (!_isAutoSaveEnabled.value) {
                _snackBarMessage.value = "Turn on auto-save contacts first"
                return@launch
            }
            if (!hasReadContactsPermission()) {
                _snackBarMessage.value = "Contacts permission required"
                return@launch
            }
            _isPhonebookRefreshRunning.value = true
            try {
                syncPhonebookContactsUseCase(PhonebookSyncMode.Delta)
                    .onSuccess { _snackBarMessage.value = "Contacts updated" }
                    .onFailure { e -> _snackBarMessage.value = e.message ?: "Refresh failed" }
            } finally {
                _isPhonebookRefreshRunning.value = false
            }
        }
    }

    private fun hasReadContactsPermission(): Boolean =
        ContextCompat.checkSelfPermission(appContext, Manifest.permission.READ_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED

    fun resetSnackbarMessage() {
        _snackBarMessage.value = null
    }
}
