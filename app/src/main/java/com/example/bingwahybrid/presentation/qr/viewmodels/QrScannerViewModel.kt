package com.example.bingwahybrid.presentation.qr.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.domain.hybridconnect.enums.ConnectionState
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.utils.DeviceUtils
import com.example.bingwahybrid.infrastructure.hybridconnect.utils.ConnectionUtils
import com.example.bingwahybrid.infrastructure.security.QRCodeDecryption
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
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

    private var currentConnectJob: Job? = null
    private var currentUrlHash: String? = null
    private var connectionStateJob: Job? = null

    fun resetConnectionState() {
        connectionStateJob?.cancel()
        currentUrlHash = null
        _isConnecting.value = false
        _isConnected.value = false
        _connectionError.value = null
        unlockProcessing()
    }

    fun handleQrCodeScanned(qrCodeData: String) {
        if (_isProcessingQrCode.value || currentConnectJob?.isActive == true) return

        lockProcessing()
        _isConnecting.value = true
        _connectionError.value = null

        currentConnectJob = viewModelScope.launch {
            try {
                connectionStateJob?.cancel()

                val decryptedUrl = QRCodeDecryption.decrypt(qrCodeData)
                val wsUrl = ConnectionUtils.normalizeUrl(decryptedUrl)
                currentUrlHash = ConnectionUtils.urlHash(wsUrl)

                observeConnectionState(currentUrlHash!!)

                val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
                val appName = DeviceUtils.getDeviceModel()

                webSocketClient.connectFromQr(
                    encryptedQrCode = qrCodeData,
                    connectId = connectId,
                    appName = appName
                )
            } catch (_: CancellationException) {
                // Job was cancelled
            } catch (e: TimeoutException) {
                _connectionError.value = e.message ?: "Connection timeout."
            } catch (e: Exception) {
                _connectionError.value = e.message ?: "Unknown error."
            } finally {
                if (!_isConnected.value) {
                    _isConnecting.value = false
                    unlockProcessing()
                }
                currentConnectJob = null
            }
        }
    }

    private fun observeConnectionState(urlHash: String) {
        connectionStateJob?.cancel()
        connectionStateJob = viewModelScope.launch {
            var wasConnected = false
            var retries = 0
            val maxRetries = 50

            while (retries < maxRetries) {
                val stateFlow = webSocketClient.connectionStates[urlHash]
                if (stateFlow != null) {
                    stateFlow.collect { state ->
                        val isCurrentlyConnected = state is ConnectionState.Connected
                        _isConnected.value = isCurrentlyConnected

                        when (state) {
                            is ConnectionState.Connected -> {
                                _isConnecting.value = false
                                _connectionError.value = null
                                if (!wasConnected && _isProcessingQrCode.value) {
                                    unlockProcessing()
                                }
                                wasConnected = true
                            }

                            is ConnectionState.Connecting,
                            is ConnectionState.Reconnecting -> {
                                _isConnecting.value = true
                                wasConnected = false
                            }

                            is ConnectionState.FatalError -> {
                                _isConnecting.value = false
                                _connectionError.value = state.message
                                if (_isProcessingQrCode.value) unlockProcessing()
                                wasConnected = false
                            }

                            is ConnectionState.Disconnected -> {
                                _isConnecting.value = false
                                if (_isProcessingQrCode.value) {
                                    unlockProcessing()
                                }
                                wasConnected = false
                            }
                        }
                    }
                } else {
                    retries++
                    kotlinx.coroutines.delay(100)
                }
            }
        }
    }

    fun clearError() {
        _connectionError.value = null
        if (!_isConnected.value) unlockProcessing()
    }

    fun setError(error: String) {
        _connectionError.value = error
        if (!_isConnected.value) unlockProcessing()
    }

    private fun lockProcessing() {
        _isProcessingQrCode.value = true
    }

    private fun unlockProcessing() {
        _isProcessingQrCode.value = false
    }
}