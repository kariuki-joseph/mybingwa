package com.example.bingwahybrid.presentation.qr

import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import androidx.core.content.ContextCompat
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.ImageButton
import com.example.bingwahybrid.R
import com.journeyapps.barcodescanner.CaptureActivity
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import java.io.InputStream

class CaptureActivityPortrait : CaptureActivity() {
    
    companion object {
        private const val REQUEST_CODE_PICK_IMAGE = 1001
        const val EXTRA_QR_CODE_DATA = "qr_code_data"
        const val ACTION_CONNECTION_START = "com.example.bingwahybrid.CONNECTION_START"
        const val ACTION_CONNECTION_SUCCESS = "com.example.bingwahybrid.CONNECTION_SUCCESS"
        const val ACTION_CONNECTION_ERROR = "com.example.bingwahybrid.CONNECTION_ERROR"
        const val EXTRA_ERROR_MESSAGE = "error_message"
    }
    
    private var isConnecting = false
    private var errorDialog: AlertDialog? = null
    private var connectingDialog: AlertDialog? = null
    private var connectedDialog: AlertDialog? = null
    
    private val connectionReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                ACTION_CONNECTION_SUCCESS -> {
                    isConnecting = false
                    showConnectedDialog()
                }
                ACTION_CONNECTION_ERROR -> {
                    isConnecting = false
                    hideConnectingDialog()
                    val errorMessage = intent.getStringExtra(EXTRA_ERROR_MESSAGE) ?: "Connection failed"
                    showError(errorMessage)
                }
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        
        val filter = IntentFilter().apply {
            addAction(ACTION_CONNECTION_SUCCESS)
            addAction(ACTION_CONNECTION_ERROR)
        }
        ContextCompat.registerReceiver(this, connectionReceiver, filter, ContextCompat.RECEIVER_EXPORTED)
        
        isConnecting = false
    }
    
    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(connectionReceiver)
        } catch (e: Exception) {
            // Receiver not registered
        }
        connectingDialog?.dismiss()
        errorDialog?.dismiss()
        connectedDialog?.dismiss()
    }

    override fun initializeContent(): DecoratedBarcodeView {
        setContentView(R.layout.custom_barcode_scanner)
        val scannerView = findViewById<DecoratedBarcodeView>(R.id.zxing_barcode_scanner)
        
        if (scannerView == null) {
            return super.initializeContent()
        }
        
        try {
            val field = CaptureActivity::class.java.getDeclaredField("barcodeScannerView")
            field.isAccessible = true
            field.set(this, scannerView)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        try {
            scannerView.barcodeView?.resume()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        findViewById<ImageButton>(R.id.btn_gallery)?.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(intent, REQUEST_CODE_PICK_IMAGE)
        }
        
        findViewById<ImageButton>(R.id.btn_flash)?.setOnClickListener {
            try {
                scannerView.setTorchOn()
            } catch (_: Exception) {
                // Torch not available
            }
        }
        
        scannerView.barcodeView?.decodeContinuous { result ->
            result?.text?.let { qrCodeData ->
                if (!isConnecting) {
                    handleQrCodeScanned(qrCodeData)
                }
            }
        }
        
        return scannerView
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        if (requestCode == REQUEST_CODE_PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            val uri: Uri? = data.data
            uri?.let {
                try {
                    val inputStream: InputStream? = contentResolver.openInputStream(it)
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    inputStream?.close()
                    
                    if (bitmap != null) {
                        val qrCodeText = decodeQRCodeFromBitmap(bitmap)
                        if (qrCodeText != null) {
                            handleQrCodeScanned(qrCodeText)
                        } else {
                            showError("No QR code found in the selected image. Please select an image containing a QR code.")
                        }
                    } else {
                        showError("Failed to load image. Please try again.")
                    }
                } catch (e: Exception) {
                    showError("Failed to load image: ${e.message ?: "Unknown error"}")
                }
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        val qrCodeData = intent.getStringExtra(EXTRA_QR_CODE_DATA)
        if (qrCodeData != null && !isConnecting) {
            handleQrCodeScanned(qrCodeData)
        }
    }
    
    
    private fun handleQrCodeScanned(qrCodeData: String) {
        if (isConnecting) return
        
        isConnecting = true
        showConnectingDialog()
        
        val intent = Intent(ACTION_CONNECTION_START).apply {
            putExtra(EXTRA_QR_CODE_DATA, qrCodeData)
        }
        sendBroadcast(intent)
    }
    
    private fun showConnectingDialog() {
        hideConnectingDialog()
        val dialogView = layoutInflater.inflate(R.layout.dialog_connecting, null)
        connectingDialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()
        connectingDialog?.show()
    }
    
    private fun hideConnectingDialog() {
        connectingDialog?.dismiss()
        connectingDialog = null
    }
    
    private fun showConnectedDialog() {
        hideConnectingDialog()
        val dialogView = layoutInflater.inflate(R.layout.dialog_connecting, null)
        val progressBar = dialogView.findViewById<android.widget.ProgressBar>(R.id.progress_bar)
        val textView = dialogView.findViewById<android.widget.TextView>(R.id.tv_connecting_status)
        
        progressBar?.visibility = android.view.View.GONE
        textView?.text = "Connected successfully!"
        
        connectedDialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()
        connectedDialog?.show()
        
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (!isFinishing && !isDestroyed) {
                connectedDialog?.dismiss()
                setResult(RESULT_CANCELED)
                finish()
            }
        }, 1000)
    }
    
    private fun showError(message: String) {
        errorDialog?.dismiss()
        errorDialog = AlertDialog.Builder(this)
            .setTitle("Error")
            .setMessage(message)
            .setPositiveButton("OK") { _, _ -> }
            .setOnDismissListener {
                isConnecting = false
            }
            .create()
        errorDialog?.show()
    }
    
    private fun decodeQRCodeFromBitmap(bitmap: android.graphics.Bitmap): String? {
        return try {
            val width = bitmap.width
            val height = bitmap.height
            val pixels = IntArray(width * height)
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
            
            val source = com.google.zxing.RGBLuminanceSource(width, height, pixels)
            val binaryBitmap = com.google.zxing.BinaryBitmap(com.google.zxing.common.HybridBinarizer(source))
            val reader = com.google.zxing.MultiFormatReader()
            
            val result = reader.decode(binaryBitmap)
            result.text
        } catch (_: Exception) {
            null
        }
    }
}
