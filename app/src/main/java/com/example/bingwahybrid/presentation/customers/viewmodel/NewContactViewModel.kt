package com.example.bingwahybrid.presentation.customers.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.utils.formatPhoneToTenDigits
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewContactViewModel @Inject constructor(
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val customerRepository: CustomerRepository,
) : ViewModel() {

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()

    private val _phone = MutableStateFlow("")
    val phone: StateFlow<String> = _phone.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _savedCustomerPhone = MutableStateFlow<String?>(null)
    val savedCustomerPhone: StateFlow<String?> = _savedCustomerPhone.asStateFlow()

    fun onNameChanged(value: String) {
        _name.value = value
    }

    fun onPhoneChanged(value: String) {
        _phone.value = value.filter { it.isDigit() }.take(PHONE_DIGIT_LIMIT)
    }

    fun saveContact() {
        val trimmedName = _name.value.trim()
        val trimmedPhone = _phone.value.trim()

        if (trimmedName.isEmpty()) {
            _errorMessage.value = "Enter a contact name"
            return
        }
        if (trimmedPhone.length != PHONE_DIGIT_LIMIT) {
            _errorMessage.value = "Enter a 10-digit phone number"
            return
        }

        val formattedPhone = formatPhoneToTenDigits(trimmedPhone)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isSaving.value = true
                _errorMessage.value = null

                if (customerRepository.isCustomerRegistered(formattedPhone)) {
                    _errorMessage.value = "A contact with this phone number already exists"
                    return@launch
                }

                getOrCreateCustomerUseCase(
                    phone = formattedPhone,
                    name = trimmedName,
                )
                _savedCustomerPhone.value = formattedPhone
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to save contact"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun resetErrorMessage() {
        _errorMessage.value = null
    }

    fun resetSavedCustomerPhone() {
        _savedCustomerPhone.value = null
    }

    companion object {
        const val PHONE_DIGIT_LIMIT = 10
    }
}
