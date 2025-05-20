package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.model.EnhancedAutoReply
import com.example.bingwahybrid.domain.repository.EnhancedAutoReplyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AutoReplyViewModel @Inject constructor(
    private val enhancedAutoReplyRepository: EnhancedAutoReplyRepository,
) : ViewModel() {
    private val _autoReplies = MutableStateFlow<List<EnhancedAutoReply>>(emptyList())
    val autoReplies: StateFlow<List<EnhancedAutoReply>> = _autoReplies.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private var selectedAutoReply: EnhancedAutoReply? = null
    private val _autoReplyMessage = MutableStateFlow("")
    val autoReplyMessage: StateFlow<String> = _autoReplyMessage.asStateFlow()

    private val _updateSuccess = MutableStateFlow(false)
    val updateSuccess: StateFlow<Boolean> = _updateSuccess.asStateFlow()

    init {
        fetchAutoReplies()
    }

    private fun fetchAutoReplies() {
        viewModelScope.launch(Dispatchers.IO) {
            enhancedAutoReplyRepository.getAllEnhancedAutoRepliesFlow().collect { replies ->
                _autoReplies.value = replies
            }
        }
    }

    fun getAutoReplyById(id: Long) {
        viewModelScope.launch {
            try {
                selectedAutoReply = enhancedAutoReplyRepository.getEnhancedAutoReplyById(id)
                _autoReplyMessage.value = selectedAutoReply?.message ?: ""
            } catch (e: Exception) {
                _message.value = e.toString()
            }
        }
    }

    fun onAutoReplyMessageChanged(message: String) {
        _autoReplyMessage.value = message
    }

    fun updateReplyMessage() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val updatedAutoReply = selectedAutoReply?.copy(
                    message = _autoReplyMessage.value
                ) ?: throw Exception("You need to select at least one instance of AutoReply")
                _updateSuccess.value = false
                enhancedAutoReplyRepository.updateEnhancedAutoReply(updatedAutoReply)
                _updateSuccess.value = true
            } catch (e: Exception) {
                _message.value = e.message.toString()
            }
        }
    }

    fun onAutoReplyStatusChanged(autoReply: EnhancedAutoReply, status: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                enhancedAutoReplyRepository.updateActiveStatus(autoReply.id, status)
                // No need to fetch replies again as we're using Flow which will update automatically
            } catch (e: Exception) {
                _message.value = e.message.toString()
            }
        }
    }

    fun resetResponseMessage() {
        _message.value = null
    }

    fun resetSuccessStatus() {
        _updateSuccess.value = false
    }
}

