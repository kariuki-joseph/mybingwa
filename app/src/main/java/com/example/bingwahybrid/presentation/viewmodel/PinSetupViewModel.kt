package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.repository.PrefsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject


@HiltViewModel
class PinSetupViewModel @Inject constructor(
    private val prefsRepository: PrefsRepository,
) : ViewModel() {

    private val pinDelay = 500L

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _isConfirming = MutableStateFlow(false)
    val isConfirming: StateFlow<Boolean> = _isConfirming

    private val _isPinError = MutableStateFlow(false)
    val isPinError: StateFlow<Boolean> = _isPinError

    private val _pinSetupSuccess = MutableStateFlow(false)
    val pinSetupSuccess: StateFlow<Boolean> = _pinSetupSuccess

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage

    private val _agentId = MutableStateFlow<UUID?>(null)

    private val _pin = MutableStateFlow("")
    val pin: StateFlow<String> = _pin

    private val _confirmPin = MutableStateFlow("")
    val confirmPin: StateFlow<String> = _confirmPin

    init {
        getCurrentAgentId()
    }

    private fun getCurrentAgentId() {
        viewModelScope.launch(Dispatchers.IO) {
            _agentId.value = prefsRepository.getAgentId()
        }
    }

    fun onDeletePin() {
        if (!isConfirming.value) {
            _pin.value = _pin.value.dropLast(1)
            return
        }
        _confirmPin.value = _confirmPin.value.dropLast(1)
    }

    fun onNumberClick(number: String) {
        if (!isConfirming.value) {
            if (_pin.value.length < 4) {
                _pin.value += number
            }
            if (_pin.value.length == 4) {
                viewModelScope.launch {
                    delay(pinDelay)
                    _isConfirming.value = true
                }
                return
            }
            return
        }

        // confirming PIN
        if (_confirmPin.value.length < 4) {
            _confirmPin.value += number
        }

        if (_confirmPin.value.length == 4) {
            if (_pin.value != _confirmPin.value) {
                _isPinError.value = true
                viewModelScope.launch {
                    delay(pinDelay+2000)
                    clearPin()
                    _isConfirming.value = false
                    _isPinError.value = false
                }
                return
            }
            viewModelScope.launch(Dispatchers.IO) {
                attemptPinSetup()
            }
        }
    }

    private suspend fun attemptPinSetup() {
        val agentId = _agentId.value
        val pin = _pin.value

        if (agentId == null) {
            _snackbarMessage.value = "Seems like you don't have an account. Please register first"
            viewModelScope.launch {
                delay(3000)
                clearPin()
                _pinSetupSuccess.value = false
                _isConfirming.value = false
            }

            return
        }

        try {
            _isLoading.value = true
            delay(1000)
            prefsRepository.savePin(pin)
            _snackbarMessage.value = "PIN setup successful"
            _pinSetupSuccess.value = true
        } catch (e: Exception) {
            clearPin()
            _snackbarMessage.value = e.message
            _pinSetupSuccess.value = false
        } finally {
            _isLoading.value = false
        }
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }

    private fun clearPin() {
        _pin.value = ""
        _confirmPin.value = ""
    }
}