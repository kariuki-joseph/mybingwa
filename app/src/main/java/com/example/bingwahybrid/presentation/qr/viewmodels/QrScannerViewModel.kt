package com.example.bingwahybrid.presentation.qr.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.devices.ConnectionManager
import com.example.bingwahybrid.domain.devices.repository.LinkedDevicesRepository
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.domain.hybridconnect.enums.ConnectionState
import com.example.bingwahybrid.domain.qr.model.QrCodePayload
import com.example.bingwahybrid.infrastructure.hybridconnect.utils.toWsUrl
import com.example.bingwahybrid.infrastructure.security.QRCodeDecryption
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.concurrent.TimeoutException
import javax.inject.Inject

private const val QR_CONNECT_TIMEOUT_MS = 5_000L

@HiltViewModel
class QrScannerViewModel @Inject constructor(
    private val webSocketClient: HybridConnectWebSocketClient,
    private val connectionManager: ConnectionManager,
    private val linkedDevicesRepository: LinkedDevicesRepository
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
    private var connectionTimeoutJob: Job? = null

    fun resetConnectionState() {
        connectionTimeoutJob?.cancel()
        connectionTimeoutJob = null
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
            var observationScheduled = false
            try {
                connectionStateJob?.cancel()

                val decryptedJson = QRCodeDecryption.decrypt(qrCodeData)

                val qrPayload = Gson().fromJson(decryptedJson, QrCodePayload::class.java)

                val wsUrl = qrPayload.url.toWsUrl()
                val deviceId = qrPayload.deviceId

                currentServerId = deviceId

                // persist device url
                linkedDevicesRepository.getDevice(deviceId)?.let {
                    linkedDevicesRepository.updateServerUrl(deviceId, qrPayload.url)
                }

                webSocketClient.connect(
                    wsUrl = wsUrl,
                    deviceId = deviceId,
                    autoReconnect = true
                )

                observeConnectionState(deviceId)
                scheduleConnectionTimeout(deviceId)
                observationScheduled = true
            } catch (_: CancellationException) {
                // Job was cancelled
            } catch (e: TimeoutException) {
                _connectionError.value = e.message ?: "Connection timeout."
            } catch (e: Exception) {
                _connectionError.value = e.message ?: "Unknown error."
            } finally {
                if (!observationScheduled && !_isConnected.value) {
                    _isConnecting.value = false
                    unlockProcessing()
                }
                currentConnectJob = null
            }
        }
    }

    private fun scheduleConnectionTimeout(serverId: String) {
        connectionTimeoutJob?.cancel()
        connectionTimeoutJob = viewModelScope.launch {
            try {
                withTimeout(QR_CONNECT_TIMEOUT_MS) {
                    var sawConnecting = false
                    connectionManager.connectionStates.map {
                        it[serverId] ?: ConnectionState.Disconnected
                    }.first { state ->
                        if (state is ConnectionState.Connecting || state is ConnectionState.Reconnecting) {
                            sawConnecting = true
                        }
                        state is ConnectionState.Connected || state is ConnectionState.FatalError || (state is ConnectionState.Disconnected && sawConnecting)
                    }
                }
            } catch (e: TimeoutCancellationException) {
                if (currentServerId != serverId) return@launch
                if (_isConnected.value) return@launch
                if (!_isConnecting.value) return@launch
                _connectionError.value =
                    "Connection timeout. Please check your WiFi network then try again."
                _isConnecting.value = false
                unlockProcessing()
                connectionStateJob?.cancel()
            } catch (e: CancellationException) {
                throw e
            } finally {
                connectionTimeoutJob = null
            }
        }
    }

    private fun cancelConnectionTimeout() {
        connectionTimeoutJob?.cancel()
        connectionTimeoutJob = null
    }

    private fun observeConnectionState(serverId: String) {
        connectionStateJob?.cancel()
        connectionStateJob = viewModelScope.launch {
            var wasConnected = false
            var seenConnectingPhase = false

            connectionManager.connectionStates.map { it[serverId] ?: ConnectionState.Disconnected }
                .collect { state ->
                    val isCurrentlyConnected = state is ConnectionState.Connected
                    _isConnected.value = isCurrentlyConnected

                    when (state) {
                        is ConnectionState.Connected -> {
                            cancelConnectionTimeout()
                            _isConnecting.value = false
                            _connectionError.value = null
                            if (!wasConnected && _isProcessingQrCode.value) {
                                unlockProcessing()
                            }
                            wasConnected = true
                        }

                        is ConnectionState.Connecting, is ConnectionState.Reconnecting -> {
                            seenConnectingPhase = true
                            _isConnecting.value = true
                            wasConnected = false
                        }

                        is ConnectionState.FatalError -> {
                            cancelConnectionTimeout()
                            _isConnecting.value = false
                            _connectionError.value = state.message
                            if (_isProcessingQrCode.value) unlockProcessing()
                            wasConnected = false
                        }

                        is ConnectionState.Disconnected -> {
                            if (!seenConnectingPhase) {
                                _isConnecting.value = true
                                return@collect
                            }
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