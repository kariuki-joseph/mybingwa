package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.repository.PrefsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class PinLoginViewModel @Inject constructor(
    private val prefsRepository: PrefsRepository,
) : ViewModel() {
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _loginSuccess = MutableStateFlow(false)
    val loginSuccess: StateFlow<Boolean> = _loginSuccess

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage

    private val _agentId = MutableStateFlow<UUID?>(null)

    private val _pin = MutableStateFlow("")
    val pin: StateFlow<String> = _pin

    init {
        getCurrentAgentId()
    }

    private fun getCurrentAgentId() {
        viewModelScope.launch(Dispatchers.IO) {
            _agentId.value = try {
                prefsRepository.getAgentId()
            } catch (e: Exception) {
                _snackbarMessage.value = "Error fetching Agent ID: ${e.message}"
                null
            }
        }
    }

    fun onDeletePin() {
        _pin.value = _pin.value.dropLast(1)
    }

    fun onNumberClick(number: String) {
        if (_pin.value.length < 4) {
            _pin.value += number
        }

        if (_pin.value.length == 4) {
            viewModelScope.launch(Dispatchers.IO) {
                attemptLogin()
            }
        }
    }

    private suspend fun attemptLogin() {
        val agentId = _agentId.value
        val pin = _pin.value
        try {

            if (agentId == null) {
                throw Exception("Seems like you are not logged in. Please login first")
            }

            _isLoading.value = true
            val storedPin = prefsRepository.getPin()
            if (storedPin == null) {
                throw Exception("No PIN set")
            } else if (storedPin != pin) {
                throw Exception("Invalid PIN")
            }

            _snackbarMessage.value = "Login successful"
            _loginSuccess.value = true

        } catch (e: Exception) {
            _pin.value = ""
            _snackbarMessage.value = e.message
            _loginSuccess.value = false
        } finally {
            _isLoading.value = false
        }
    }

    fun resetSnackbarMessage(){
        _snackbarMessage.value = null
    }
}