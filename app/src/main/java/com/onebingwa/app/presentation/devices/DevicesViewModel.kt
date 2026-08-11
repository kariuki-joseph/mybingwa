package com.onebingwa.app.presentation.devices

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.domain.port.inbound.DevicesPort
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DevicesViewModel @Inject constructor(
    private val devicesPort: DevicesPort,
) : ViewModel() {

    private val _devices = MutableStateFlow<List<Device>>(emptyList())
    val devices: StateFlow<List<Device>> = _devices.asStateFlow()

    private val _currentDeviceId = MutableStateFlow<String?>(null)
    val currentDeviceId: StateFlow<String?> = _currentDeviceId.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isLoading.value = true
                val current = runCatching { devicesPort.getOrClaimCurrentDevice() }.getOrNull()
                _currentDeviceId.value = current?.deviceId
                _devices.value = devicesPort.listMyDevices()
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to load devices"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun renameDevice(deviceId: String, name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            _message.value = "Name cannot be empty"
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isSaving.value = true
                devicesPort.renameDevice(deviceId, trimmed)
                _devices.value = devicesPort.listMyDevices()
                _message.value = "Name updated"
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to update name"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deleteDevice(deviceId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isSaving.value = true
                devicesPort.deleteDevice(deviceId)
                val current = runCatching { devicesPort.getOrClaimCurrentDevice() }.getOrNull()
                _currentDeviceId.value = current?.deviceId
                _devices.value = devicesPort.listMyDevices()
                _message.value = "Device deleted"
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to delete device"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
