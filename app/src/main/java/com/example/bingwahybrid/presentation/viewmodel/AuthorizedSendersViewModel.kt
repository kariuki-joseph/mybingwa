package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.sms.model.AuthorizedSender
import com.example.bingwahybrid.domain.settings.repository.AuthorizedSenderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthorizedSendersViewModel @Inject constructor(
    private val authorizedSenderRepository: AuthorizedSenderRepository,
) : ViewModel() {

    val authorizedSenders: StateFlow<List<AuthorizedSender>> =
        authorizedSenderRepository.authorizedSenders.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    private val _isAddDialogVisible = MutableStateFlow(false)
    val isAddDialogVisible: StateFlow<Boolean> = _isAddDialogVisible.asStateFlow()

    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber: StateFlow<String> = _phoneNumber.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun showAddDialog() {
        _isAddDialogVisible.value = true
    }

    fun hideAddDialog() {
        _isAddDialogVisible.value = false
        _phoneNumber.value = ""
    }

    fun updatePhoneNumber(number: String) {
        _phoneNumber.value = number
    }

    fun addAuthorizedSender() {
        viewModelScope.launch {
            try {
                val number = _phoneNumber.value.trim()
                if (number.isEmpty()) {
                    _snackbarMessage.value = "Phone number cannot be empty"
                    return@launch
                }

                if (authorizedSenderRepository.isSenderAuthorized(number)) {
                    _snackbarMessage.value = "This sender is already authorized"
                    return@launch
                }

                val newSender = AuthorizedSender(
                    id = 0, // Room will auto-generate ID
                    sender = number
                )
                authorizedSenderRepository.addAuthorizedSender(newSender)
                _snackbarMessage.value = "Sender added successfully"
                hideAddDialog()
            } catch (e: Exception) {
                _snackbarMessage.value = "Error adding sender: ${e.message}"
            }
        }
    }

    fun deleteAuthorizedSender(sender: AuthorizedSender) {
        viewModelScope.launch {
            try {
                authorizedSenderRepository.deleteSender(sender)
                _snackbarMessage.value = "Sender removed successfully"
            } catch (e: Exception) {
                _snackbarMessage.value = "Error removing sender: ${e.message}"
            }
        }
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }
}
