package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.model.Agent
import com.example.bingwahybrid.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OtpVerificationViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val agent: StateFlow<Agent?> = authRepository.agent

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email

    private val _otp = MutableStateFlow(mutableListOf("", "", "", "", "", ""))
    val otp: StateFlow<MutableList<String>> = _otp

    private val _timerSeconds = MutableStateFlow(120)
    val timerSeconds: StateFlow<Int> = _timerSeconds

    private val _otpVerificationSuccess = MutableStateFlow(false)
    val otpVerificationSuccess: StateFlow<Boolean> = _otpVerificationSuccess

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage


    init {
        fetchAgent()
        updateTimer()
    }

    fun onOtpChanged(otp: List<String>) {
        _otp.value = otp.toMutableList()
    }

    private fun fetchAgent() {
        viewModelScope.launch(Dispatchers.IO) {
            authRepository.fetchAgent()
        }

        agent.onEach { value ->
            if (value != null) {
                _email.value = value.email
            }
        }.launchIn(viewModelScope)
    }

    private fun updateTimer() {
        viewModelScope.launch(Dispatchers.IO) {
            while (_timerSeconds.value > 0) {
                delay(1000)
                _timerSeconds.value -= 1
            }
        }
    }

    fun verifyOtp() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val otp = _otp.value.joinToString("")
                _isLoading.value = true
                authRepository.verifyOtp(otp)
                _otpVerificationSuccess.value = true
            } catch (e: Exception) {
                _snackbarMessage.value = e.message
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resendOtp() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isLoading.value = true
                authRepository.resendOtp()
                _isLoading.value = false
                _timerSeconds.value = 120
                updateTimer()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }
}