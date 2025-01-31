package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.repository.HybridConnectRepository
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.services.SocketService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HybridConnectViewModel @Inject constructor(
    private val socketService: SocketService,
    private val prefsRepository: PrefsRepository,
    private val hybridConnectRepository: HybridConnectRepository,
) : ViewModel() {
    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _connectId = MutableStateFlow<String?>(null)
    val connectId: StateFlow<String?> = _connectId.asStateFlow()

    private val _isOnline = MutableStateFlow(false)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _connectedCount = MutableStateFlow(0)
    val connectedCount: StateFlow<Int> = _connectedCount.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    init {
        socketService.connect()
        fetchConnectId()
    }

    private fun fetchConnectId() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val connectId = hybridConnectRepository.generateConnectId()
                _connectId.value = connectId
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun generateConnectId() {
        viewModelScope.launch {
            try {
                _isGenerating.value = true
                val connectId = prefsRepository.getSetting(AppSetting.APP_CONNECT_ID)
                if (connectId.isNotEmpty()) {
                    _connectId.value = connectId
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isGenerating.value = false
            }
        }
    }


    fun resetErrorMessage(){
        _errorMessage.value = null
    }
    fun resetSuccessMessage(){
        _successMessage.value = null
    }

}