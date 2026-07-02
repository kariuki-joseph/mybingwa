package com.example.bingwahybrid.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.model.AutoReply
import com.example.bingwahybrid.domain.settings.repository.AutoReplyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AutoReplyViewModel @Inject constructor(
    private val autoReplyRepository: AutoReplyRepository,
) : ViewModel() {
    val autoRepliesFlow: StateFlow<List<AutoReply>> = autoReplyRepository.getAllAutoRepliesFlow()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private var selectedAutoReply: AutoReply? = null

    // State for the auto-reply form
    private val _autoReplyMessage = MutableStateFlow("")
    val autoReplyMessage: StateFlow<String> = _autoReplyMessage.asStateFlow()

    private val _autoReplyTitle = MutableStateFlow("")
    val autoReplyTitle: StateFlow<String> = _autoReplyTitle.asStateFlow()

    private val _autoReplyType = MutableStateFlow<AutoReplyType>(AutoReplyType.FAILED)
    val autoReplyType: StateFlow<AutoReplyType> = _autoReplyType.asStateFlow()

    private val _transactionAmount = MutableStateFlow("")
    val transactionAmount: StateFlow<String> = _transactionAmount.asStateFlow()

    private val _isActive = MutableStateFlow(false)
    val isActive: StateFlow<Boolean> = _isActive.asStateFlow()

    private val _showAmountInput = MutableStateFlow(false)
    val showAmountInput: StateFlow<Boolean> = _showAmountInput.asStateFlow()

    private val _updateSuccess = MutableStateFlow(false)
    val updateSuccess: StateFlow<Boolean> = _updateSuccess.asStateFlow()

    fun getAutoReplyById(id: Long) {
        viewModelScope.launch {
            try {
                selectedAutoReply = autoReplyRepository.getAutoReplyById(id)

                // Set form state from selected auto reply
                selectedAutoReply?.let { autoReply ->
                    _autoReplyMessage.value = autoReply.message
                    _autoReplyTitle.value = autoReply.title
                    _autoReplyType.value = autoReply.type
                    _isActive.value = autoReply.isActive

                    // Show amount field if auto-reply has amount
                    autoReply.amount?.let { amount ->
                        _transactionAmount.value = amount.toString()
                        _showAmountInput.value = true
                    }
                }
            } catch (e: Exception) {
                _message.value = e.toString()
            }
        }
    }

    fun onAutoReplyMessageChanged(message: String) {
        _autoReplyMessage.value = message
    }

    fun onAutoReplyTitleChanged(title: String) {
        _autoReplyTitle.value = title
    }

    fun onAutoReplyTypeChanged(type: AutoReplyType) {
        _autoReplyType.value = type
    }

    fun onTransactionAmountChanged(amount: String) {
        // Only allow numeric values
        if (amount.isEmpty() || amount.all { it.isDigit() }) {
            _transactionAmount.value = amount
        }
    }

    fun onIsActiveChanged(active: Boolean) {
        _isActive.value = active
    }

    fun updateAutoReply() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _updateSuccess.value = false

                // Create or update the auto reply
                if (selectedAutoReply != null) {
                    // Update existing auto reply
                    val updatedAutoReply = selectedAutoReply!!.copy(
                        title = _autoReplyTitle.value,
                        message = _autoReplyMessage.value,
                        type = _autoReplyType.value,
                        isActive = _isActive.value,
                        amount = if (_showAmountInput.value) {
                            _transactionAmount.value.toIntOrNull()
                        } else {
                            null
                        }
                    )
                    Log.d("AutoRep", "Updating auto reply: $updatedAutoReply")

                    autoReplyRepository.updateAutoReply(updatedAutoReply)
                } else {
                    // Create new auto reply
                    val newAutoReply = AutoReply(
                        title = _autoReplyTitle.value,
                        message = _autoReplyMessage.value,
                        type = _autoReplyType.value,
                        isActive = _isActive.value,
                        amount = if (_showAmountInput.value) {
                            _transactionAmount.value.toIntOrNull()
                        } else {
                            null
                        }
                    )
                    Log.d("AutoRep", "Creating new auto reply: $newAutoReply")
                    autoReplyRepository.addAutoReply(newAutoReply)
                }

                _updateSuccess.value = true
            } catch (e: Exception) {
                _message.value = e.message.toString()
            }
        }
    }

    fun onAutoReplyStatusChanged(autoReply: AutoReply, status: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                autoReplyRepository.updateAutoReply(autoReply.copy(isActive = status))
            } catch (e: Exception) {
                _message.value = e.message.toString()
            }
        }
    }

    fun resetSuccessStatus() {
        _updateSuccess.value = false
    }

    fun toggleAmountInputVisibility() {
        _showAmountInput.value = !_showAmountInput.value

        // Clear the amount when hiding the field
        if (!_showAmountInput.value) {
            _transactionAmount.value = ""
        }
    }

    fun deleteAutoReply(id: Long? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Use the provided ID or fall back to the selectedAutoReply's ID
                val autoReplyId = id ?: selectedAutoReply?.id
                autoReplyId?.let { replyId ->
                    val success = autoReplyRepository.deleteAutoReply(replyId)
                    if (success) {
                        _updateSuccess.value = true
                    } else {
                        _message.value = "Failed to delete auto-reply"
                    }
                } ?: run {
                    _message.value = "No auto-reply selected for deletion"
                }
            } catch (e: Exception) {
                _message.value = "Error deleting auto-reply: ${e.message}"
            }
        }
    }
}
