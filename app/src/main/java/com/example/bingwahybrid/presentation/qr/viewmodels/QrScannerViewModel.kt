package com.example.bingwahybrid.presentation.qr.viewmodels

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.hybridconnect.enums.ConnectionState
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.presentation.qr.CaptureActivityPortrait
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.NotFoundException
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.crypto.BadPaddingException
import javax.inject.Inject

@HiltViewModel
class QrScannerViewModel @Inject constructor(
    private val webSocketClient: HybridConnectWebSocketClient,
    private val settingsRepository: SettingsRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _isConnecting = MutableStateFlow(false)
    val isConnecting: StateFlow<Boolean> = _isConnecting.asStateFlow()

    private val _connectionError = MutableStateFlow<String?>(null)
    val connectionError: StateFlow<String?> = _connectionError.asStateFlow()
    
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _shouldStartScan = MutableStateFlow(false)
    val shouldStartScan: StateFlow<Boolean> = _shouldStartScan.asStateFlow()
    
    private var _lastScannedQrCode: String = ""
    
    private val connectionReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                com.example.bingwahybrid.presentation.qr.CaptureActivityPortrait.ACTION_CONNECTION_START -> {
                    val qrCodeData = intent.getStringExtra(com.example.bingwahybrid.presentation.qr.CaptureActivityPortrait.EXTRA_QR_CODE_DATA)
                    qrCodeData?.let { handleQrCodeScanned(it) }
                }
            }
        }
    }

    init {
        _toastMessage.value = null
        val filter = IntentFilter(com.example.bingwahybrid.presentation.qr.CaptureActivityPortrait.ACTION_CONNECTION_START)
        context.registerReceiver(connectionReceiver, filter, android.content.Context.RECEIVER_EXPORTED)
        viewModelScope.launch {
            webSocketClient.connectionState.collect { state ->
                _isConnected.value = state is ConnectionState.Connected
                _isConnecting.value = state is ConnectionState.Connecting || state is ConnectionState.Reconnecting
                
                when (state) {
                    is ConnectionState.Connected -> {
                        _connectionError.value = null
                        _toastMessage.value = null
                        context.sendBroadcast(
                            Intent(CaptureActivityPortrait.ACTION_CONNECTION_SUCCESS).apply {
                                putExtra(CaptureActivityPortrait.EXTRA_QR_CODE_DATA, _lastScannedQrCode)
                            }
                        )
                    }
                    is ConnectionState.FatalError -> {
                        _isConnecting.value = false
                        _connectionError.value = state.message
                        _toastMessage.value = state.message
                        context.sendBroadcast(
                            Intent(CaptureActivityPortrait.ACTION_CONNECTION_ERROR).apply {
                                putExtra(CaptureActivityPortrait.EXTRA_ERROR_MESSAGE, state.message)
                            }
                        )
                    }
                    is ConnectionState.Disconnected,
                    is ConnectionState.Connecting,
                    is ConnectionState.Reconnecting -> {
                        if (state is ConnectionState.Disconnected) {
                            _isConnecting.value = false
                        }
                    }
                }
            }
        }
    }

    fun startScanning() {
        _shouldStartScan.value = true
        _connectionError.value = null
        _toastMessage.value = null
    }

    fun resetScanFlag() {
        _shouldStartScan.value = false
    }

    fun handleQrCodeScanned(qrCodeData: String) {
        _lastScannedQrCode = qrCodeData
        viewModelScope.launch {
            try {
                _isConnecting.value = true
                _connectionError.value = null
                _toastMessage.value = null

                val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
                val appName = com.example.bingwahybrid.domain.utils.DeviceUtils.getDeviceModel()

                webSocketClient.connectFromQr(
                    encryptedQrCode = qrCodeData,
                    connectId = connectId,
                    appName = appName
                )
            } catch (e: Exception) {
                _isConnecting.value = false
                val errorMessage = when {
                    e.message?.contains("decrypt", ignoreCase = true) == true -> {
                        "Invalid QR code. The decryption key may be incorrect or the QR code is corrupted."
                    }
                    e.message?.contains("BadPaddingException", ignoreCase = true) == true -> {
                        "Invalid QR code. The decryption key may be incorrect or the QR code is corrupted."
                    }
                    e.message?.contains("decryption key", ignoreCase = true) == true -> {
                        e.message ?: "Invalid QR code. The decryption key may be incorrect."
                    }
                    e.message?.contains("Invalid QR code format", ignoreCase = true) == true -> {
                        e.message ?: "Invalid QR code format."
                    }
                    e.message?.contains("connection", ignoreCase = true) == true -> {
                        "Connection failed: ${e.message}"
                    }
                    else -> {
                        "Failed to connect: ${e.message ?: "Unknown error"}"
                    }
                }
                context.sendBroadcast(
                    Intent(CaptureActivityPortrait.ACTION_CONNECTION_ERROR).apply {
                        putExtra(CaptureActivityPortrait.EXTRA_ERROR_MESSAGE, errorMessage)
                    }
                )
                _toastMessage.value = errorMessage
                _connectionError.value = null
            }
        }
    }

    fun setError(error: String) {
        _toastMessage.value = error
        _connectionError.value = null
    }
    
    fun clearToastMessage() {
        _toastMessage.value = null
    }

    fun decodeQRCodeFromBitmap(bitmap: Bitmap): String? {
        return try {
            val width = bitmap.width
            val height = bitmap.height
            val pixels = IntArray(width * height)
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
            
            val source = RGBLuminanceSource(width, height, pixels)
            val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
            val reader = MultiFormatReader()
            
            val result = reader.decode(binaryBitmap)
            result.text as? String
        } catch (e: NotFoundException) {
            throw Exception("No QR code found in the image. Please select an image containing a QR code.")
        } catch (e: Exception) {
            throw Exception("Failed to read QR code from image: ${e.message ?: "Unknown error"}")
        }
    }

    fun handleImageQrCodeScan(bitmap: Bitmap?) {
        if (bitmap == null) {
            _toastMessage.value = "Failed to load image. Please try again."
            return
        }

        try {
            val qrCodeText = decodeQRCodeFromBitmap(bitmap)
            if (qrCodeText != null) {
                handleQrCodeScanned(qrCodeText)
            } else {
                _toastMessage.value = "No QR code found in the selected image. Please select an image containing a QR code."
            }
        } catch (e: Exception) {
            _toastMessage.value = e.message ?: "Failed to read QR code from image"
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        try {
            context.unregisterReceiver(connectionReceiver)
        } catch (e: Exception) {
            // Receiver not registered
        }
    }
}
