package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage

    private val _fullName = MutableStateFlow("")
    val fullName: StateFlow<String> = _fullName

    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber: StateFlow<String> = _phoneNumber

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email

    private val _pin = MutableStateFlow("")

    // errors
    private val _fullNameError = MutableStateFlow<String?>(null)
    val fullNameError: StateFlow<String?> = _fullNameError

    private val _phoneNumberError = MutableStateFlow<String?>(null)
    val phoneNumberError: StateFlow<String?> = _phoneNumberError

    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError

    init {
        loadProfileInfo()
    }

    fun onFullNameChange(fullName: String) {
        if(_fullNameError.value != null) _fullNameError.value = null
        _fullName.value = fullName
    }

    fun onPhoneNumberChange(phoneNumber: String) {
        if(_phoneNumberError.value != null) _phoneNumberError.value = null
        _phoneNumber.value = phoneNumber
    }

    fun onEmailChange(email: String) {
        if(_emailError.value != null) _emailError.value = null
        _email.value = email
    }

    fun updateProfile() {
        resetSnackbarMessage()
        if (!validateInputs()) return

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isLoading.value = true
                authRepository.updateProfile(
                    _fullName.value,
                    _phoneNumber.value,
                    _email.value,
                    _pin.value
                )
                _snackbarMessage.value = "Profile updated successfully"
            } catch (e: Exception) {
                _snackbarMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun loadProfileInfo() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val agent = authRepository.getAgent()
                _fullName.value = agent.fullName
                _phoneNumber.value = agent.phoneNumber
                _email.value = agent.email
                _pin.value = agent.pin
            } catch (e: Exception) {
                _snackbarMessage.value = e.message
            }
        }
    }


    private fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }

    private fun validateInputs(): Boolean {
        clearErrors()
        var isValid = true

        if (fullName.value.isEmpty()) {
            _fullNameError.value = "Full name is required"
            isValid = false
        } else if (fullName.value.length < 3) {
            _fullNameError.value = "Full name must be at least 3 characters"
            isValid = false
        }

        if (phoneNumber.value.isEmpty()) {
            _phoneNumberError.value = "Phone number is required"
            isValid = false
        } else if (!phoneNumber.value.matches(Regex("^[0-9]{10}$"))) {
            _phoneNumberError.value = "Phone number must be 10 digits"
            isValid = false
        }

        if (email.value.isEmpty()) {
            _emailError.value = "Email is required"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.value).matches()) {
            _emailError.value = "Invalid email format"
            isValid = false
        }
        return isValid
    }

    private fun clearErrors() {
        _fullNameError.value = null
        _phoneNumberError.value = null
        _emailError.value = null
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }
}