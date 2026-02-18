package com.example.bingwahybrid.presentation.qr.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.hybridconnect.enums.ConnectionState
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.domain.utils.DeviceUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeoutException
import javax.inject.Inject

@HiltViewModel
class QrScannerViewModel @Inject constructor(
    private val webSocketClient: HybridConnectWebSocketClient,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _isConnecting = MutableStateFlow(false)
    val isConnecting: StateFlow<Boolean> = _isConnecting.asStateFlow()

    private val _connectionError = MutableStateFlow<String?>(null)
    val connectionError: StateFlow<String?> = _connectionError.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _isProcessingQrCode = MutableStateFlow(false)
    val isProcessingQrCode: StateFlow<Boolean> = _isProcessingQrCode.asStateFlow()

    init {
        viewModelScope.launch {
            var wasConnected = false
            webSocketClient.connectionState.collect { state ->
                val isCurrentlyConnected = state is ConnectionState.Connected
                _isConnected.value = isCurrentlyConnected

                when (state) {
                    is ConnectionState.Connected -> {
                        _isConnecting.value = false
                        _connectionError.value = null
                        // Only unlock processing if we just transitioned to connected (not if already connected)
                        if (!wasConnected && _isProcessingQrCode.value) {
                            unlockProcessing()
                        }
                        wasConnected = true
                    }

                    is ConnectionState.Connecting -> {
                        _isConnecting.value = true
                        wasConnected = false
                    }

                    is ConnectionState.Reconnecting -> {
                        _isConnecting.value = true
                        wasConnected = false
                    }

                    is ConnectionState.FatalError -> {
                        _isConnecting.value = false
                        _connectionError.value = state.message
                        wasConnected = false
                    }

                    is ConnectionState.Disconnected -> {
                        _isConnecting.value = false
                        if (_isProcessingQrCode.value && !isCurrentlyConnected) {
                            unlockProcessing()
                        }
                        wasConnected = false
                    }
                }
            }
        }
    }

    fun resetConnectionState() {
        _isConnecting.value = false
        _isConnected.value = false
        _connectionError.value = null
        unlockProcessing()
    }

    fun handleQrCodeScanned(qrCodeData: String) {
        lockProcessing()
        viewModelScope.launch {
            try {
                _connectionError.value = null
                webSocketClient.disconnect()
                val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
                val appName = DeviceUtils.getDeviceModel()
                webSocketClient.connectFromQr(
                    encryptedQrCode = qrCodeData,
                    connectId = connectId,
                    appName = appName
                )
            } catch (_: CancellationException) {
                unlockProcessing()
            } catch (e: TimeoutException) {
                _connectionError.value = e.message ?: "Connection timeout."
                _isConnecting.value = false
                unlockProcessing()
            } catch (_: Exception) {
            }
        }
    }

    fun clearError() {
        _connectionError.value = null
        unlockProcessing()
    }

    fun setError(error: String) {
        _connectionError.value = error
        unlockProcessing() // Unlock when error is set
    }

    fun lockProcessing() {
        _isProcessingQrCode.value = true
    }

    fun unlockProcessing() {
        _isProcessingQrCode.value = false
    }
}
