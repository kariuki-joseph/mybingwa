package com.onebingwa.app.presentation.apikeys

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onebingwa.app.apikeys.domain.model.ApiKey
import com.onebingwa.app.apikeys.domain.model.ApiKeyScopes
import com.onebingwa.app.apikeys.domain.model.CreatedApiKey
import com.onebingwa.app.apikeys.domain.port.inbound.ApiKeysPort
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ApiKeysViewModel @Inject constructor(
    private val apiKeysPort: ApiKeysPort,
) : ViewModel() {

    private val _keys = MutableStateFlow<List<ApiKey>>(emptyList())
    val keys: StateFlow<List<ApiKey>> = _keys.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _newlyCreatedKey = MutableStateFlow<CreatedApiKey?>(null)
    val newlyCreatedKey: StateFlow<CreatedApiKey?> = _newlyCreatedKey.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isLoading.value = true
                _keys.value = apiKeysPort.listKeys()
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to load API keys"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createKey(name: String, scopes: List<String> = listOf(ApiKeyScopes.TRANSACTIONS_WRITE)) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            _message.value = "Name cannot be empty"
            return
        }
        if (scopes.isEmpty()) {
            _message.value = "Select at least one scope"
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isSaving.value = true
                val created = apiKeysPort.createKey(name = trimmed, scopes = scopes)
                _keys.value = apiKeysPort.listKeys()
                _newlyCreatedKey.value = created
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to create API key"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun updateKey(id: String, name: String, scopes: List<String>) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            _message.value = "Name cannot be empty"
            return
        }
        if (scopes.isEmpty()) {
            _message.value = "Select at least one scope"
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isSaving.value = true
                apiKeysPort.updateKey(id = id, name = trimmed, scopes = scopes)
                _keys.value = apiKeysPort.listKeys()
                _message.value = "API key updated"
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to update API key"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun revokeKey(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isSaving.value = true
                apiKeysPort.revokeKey(id)
                _keys.value = apiKeysPort.listKeys()
                _message.value = "API key revoked"
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to revoke API key"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun clearNewlyCreatedKey() {
        _newlyCreatedKey.value = null
    }

    fun clearMessage() {
        _message.value = null
    }
}
