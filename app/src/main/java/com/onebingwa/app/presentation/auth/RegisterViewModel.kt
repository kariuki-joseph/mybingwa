package com.onebingwa.app.presentation.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onebingwa.app.application.auth.AuthFacade
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authFacade: AuthFacade,
) : ViewModel() {
    private val _firstName = MutableStateFlow("")
    val firstName: StateFlow<String> = _firstName.asStateFlow()

    private val _lastName = MutableStateFlow("")
    val lastName: StateFlow<String> = _lastName.asStateFlow()

    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber: StateFlow<String> = _phoneNumber.asStateFlow()

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _pin = MutableStateFlow("")
    val pin: StateFlow<String> = _pin.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _registerSuccess = MutableStateFlow(false)
    val registerSuccess: StateFlow<Boolean> = _registerSuccess.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun onFirstNameChanged(value: String) {
        _errorMessage.value = null
        _firstName.value = value
    }

    fun onLastNameChanged(value: String) {
        _errorMessage.value = null
        _lastName.value = value
    }

    fun onPhoneNumberChanged(value: String) {
        _errorMessage.value = null
        _phoneNumber.value = value.filter { it.isDigit() }.take(12)
    }

    fun onEmailChanged(value: String) {
        _errorMessage.value = null
        _email.value = value
    }

    fun onPinChanged(value: String) {
        _errorMessage.value = null
        _pin.value = value.filter { it.isDigit() }.take(4)
    }

    fun register() {
        if (!validate()) return

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isLoading.value = true
                authFacade.register(
                    firstName = _firstName.value.trim(),
                    lastName = _lastName.value.trim(),
                    phoneNumber = _phoneNumber.value.trim(),
                    email = _email.value.trim(),
                    pin = _pin.value,
                )
                _registerSuccess.value = true
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Registration failed"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun validate(): Boolean {
        when {
            _firstName.value.trim().length < 2 -> {
                _errorMessage.value = "First name is required"
                return false
            }
            _lastName.value.trim().length < 2 -> {
                _errorMessage.value = "Last name is required"
                return false
            }
            _phoneNumber.value.length < 9 -> {
                _errorMessage.value = "Enter a valid phone number"
                return false
            }
            !Patterns.EMAIL_ADDRESS.matcher(_email.value.trim()).matches() -> {
                _errorMessage.value = "Invalid email address"
                return false
            }
            _pin.value.length != 4 -> {
                _errorMessage.value = "PIN must be 4 digits"
                return false
            }
        }
        return true
    }
}
