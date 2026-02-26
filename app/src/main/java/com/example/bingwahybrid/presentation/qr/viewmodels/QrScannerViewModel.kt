package com.example.bingwahybrid.presentation.qr.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.devices.ConnectionManager
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.domain.hybridconnect.enums.ConnectionState
import com.example.bingwahybrid.domain.qr.model.ConnectionPayload
import com.example.bingwahybrid.domain.qr.model.QrCodePayload
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.utils.DeviceUtils
import com.example.bingwahybrid.infrastructure.hybridconnect.utils.ConnectionUtils
import com.example.bingwahybrid.infrastructure.security.QRCodeDecryption
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.concurrent.TimeoutException
import javax.inject.Inject

@HiltViewModel
class QrScannerViewModel @Inject constructor(
    private val webSocketClient: HybridConnectWebSocketClient,
    private val settingsRepository: SettingsRepository,
    private val connectionManager: ConnectionManager,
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
    private var currentServerId: String? = null
    private var connectionStateJob: Job? = null

    fun resetConnectionState() {
        connectionStateJob?.cancel()
        currentServerId = null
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

                val decryptedJson = QRCodeDecryption.decrypt(qrCodeData)

                val qrPayload = Gson().fromJson(decryptedJson, QrCodePayload::class.java)

                val wsUrl = ConnectionUtils.normalizeUrl(qrPayload.url)
                val deviceId = qrPayload.deviceId
                val fcmToken = qrPayload.fcmToken
                val deviceName = qrPayload.deviceName

                currentServerId = deviceId

                observeConnectionState(currentServerId!!)

                val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
                val appName = DeviceUtils.getDeviceModel()

                val connectionPayload = ConnectionPayload(
                    deviceId = deviceId,
                    connectId = connectId,
                    fcmToken = fcmToken,
                    appName = appName,
                    deviceName = deviceName,
                    url = wsUrl
                )

                webSocketClient.connect(
                    wsUrl = wsUrl,
                    payload = connectionPayload,
                    autoReconnect = false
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

    private fun observeConnectionState(serverId: String) {
        connectionStateJob?.cancel()
        connectionStateJob = viewModelScope.launch {
            var wasConnected = false

            connectionManager.connectionStates
                .map { it[serverId] ?: ConnectionState.Disconnected }
                .collect { state ->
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