package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.model.Agent
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.usecase.GetLoggedInAgentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PinLoginViewModel @Inject constructor(
    private val prefsRepository: PrefsRepository,
    private val getLoggedInAgentUseCase: GetLoggedInAgentUseCase,
) : ViewModel() {
    val agent: StateFlow<Agent?> = getLoggedInAgentUseCase.agent

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _loginSuccess = MutableStateFlow(false)
    val loginSuccess: StateFlow<Boolean> = _loginSuccess

    private val _pin = MutableStateFlow("")
    val pin: StateFlow<String> = _pin

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        getLoggedInAgent()

    }

    private fun getLoggedInAgent() {
        viewModelScope.launch(Dispatchers.IO) {
            getLoggedInAgentUseCase()
        }
    }

    fun onDeletePin() {
        _pin.value = _pin.value.dropLast(1)
    }

    fun onNumberClick(number: String) {
        if (errorMessage.value != null) return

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
        val pin = _pin.value
        try {
            if (agent.value == null) {
                throw Exception("Seems like you are not logged in. Please login first")
            }

            _isLoading.value = true
            val storedPin = prefsRepository.getPin()
            if (storedPin != pin) {
                throw Exception("Wrong PIN. Please try again")
            }

            _loginSuccess.value = true

        } catch (e: Exception) {
            _errorMessage.value = e.message
            _loginSuccess.value = false
            resetErrorMessage()
        } finally {
            _isLoading.value = false
        }
    }

    private fun resetErrorMessage() {
        viewModelScope.launch {
            delay(2000)
            _pin.value = ""
            _errorMessage.value = null
        }
    }
}