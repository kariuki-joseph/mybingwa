package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.model.AutoReply
import com.example.bingwahybrid.domain.repository.AutoReplyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AutoReplyViewModel @Inject constructor(
    private val autoReplyRepository: AutoReplyRepository,
) : ViewModel() {

    private val _autoReplies = MutableStateFlow<List<AutoReply>>(emptyList())
    val autoReplies: StateFlow<List<AutoReply>> = _autoReplies.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private var selectedAutoReply: AutoReply? = null
    private val _autoReplyMessage = MutableStateFlow("")
    val autoReplyMessage: StateFlow<String> = _autoReplyMessage.asStateFlow()

    private val _updateSuccess = MutableStateFlow(false)
    val updateSuccess: StateFlow<Boolean> = _updateSuccess.asStateFlow()

    init {
        fetchAutoReplies()
    }

    private fun fetchAutoReplies() {
        viewModelScope.launch(Dispatchers.IO) {
            _autoReplies.value = autoReplyRepository.getAutoReplies()
        }
    }

    fun onSelectedAutoReplyChange(autoReply: AutoReply?) {
        selectedAutoReply = autoReply
    }

    fun onAutoReplyMessageChanged(message: String) {
        _autoReplyMessage.value = message
    }

    fun updateReplyMessage(){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val updatedAutoReply = selectedAutoReply?.copy(
                    message = _autoReplyMessage.value
                ) ?: throw Exception("You need to select at least one instance of AutoReply")
                _updateSuccess.value = false
                autoReplyRepository.updateAutoReply(updatedAutoReply)
                _updateSuccess.value = true
                // fetch updated auto-replies
                fetchAutoReplies()
            } catch (e: Exception){
               _message.value = e.message.toString()
            }
        }
    }

    fun onAutoReplyStatusChanged(autoReply: AutoReply, status: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (status) {
                    autoReplyRepository.activateAutoReply(autoReply.type)
                } else {
                    autoReplyRepository.deactivateAutoReply(autoReply.type)
                }
                // load new auto-replies
                fetchAutoReplies()
            } catch (e: Exception) {
               _message.value = e.message.toString()
            }
        }
    }

    fun resetResponseMessage(){
        _message.value = null
    }

    fun resetSuccessStatus(){
        _updateSuccess.value = false
    }
}