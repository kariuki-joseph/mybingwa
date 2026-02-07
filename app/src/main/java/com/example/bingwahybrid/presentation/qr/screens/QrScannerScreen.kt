package com.example.bingwahybrid.presentation.qr.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.R
import com.example.bingwahybrid.presentation.qr.viewmodels.QrScannerViewModel
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.delay
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrScannerScreen(
    navController: NavHostController,
    viewModel: QrScannerViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isConnected by viewModel.isConnected.collectAsState()
    val isConnecting by viewModel.isConnecting.collectAsState()
    val connectionError by viewModel.connectionError.collectAsState()

    var hasCameraPermission by remember { mutableStateOf(false) }
    var showPermissionRationale by remember { mutableStateOf(false) }
    val isProcessingQrCode by viewModel.isProcessingQrCode.collectAsState()

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (!isGranted) {
            showPermissionRationale = true
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val bitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
                inputStream?.close()

                if (bitmap != null) {
                    val image = InputImage.fromBitmap(bitmap, 0)
                    val scanner = BarcodeScanning.getClient()
                    scanner.process(image)
                        .addOnSuccessListener { barcodes ->
                            val qrCode =
                                barcodes.firstOrNull { barcode -> barcode.format == Barcode.FORMAT_QR_CODE }
                            qrCode?.rawValue?.let { qrCodeData ->
                                viewModel.handleQrCodeScanned(qrCodeData)
                            } ?: run {
                                viewModel.setError("No QR code found in the selected image")
                            }
                        }
                        .addOnFailureListener { e ->
                            viewModel.setError("Failed to read QR code: ${e.message}")
                        }
                }
            } catch (e: Exception) {
                viewModel.setError("Failed to load image: ${e.message}")
            }
        }
    }

    // Check camera permission on launch
    LaunchedEffect(Unit) {
        viewModel.resetConnectionState()
        val permissionStatus = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        )
        hasCameraPermission = permissionStatus == PackageManager.PERMISSION_GRANTED

        if (!hasCameraPermission) {
            // Request permission automatically
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Handle connection success - navigate back after showing success
    LaunchedEffect(isConnected) {
        if (isConnected) {
            delay(2000) // Show success message for 2 seconds
            navController.popBackStack()
        }
    }

    // ViewModel handles unlocking via StateFlow - no need for LaunchedEffect here
    // The ViewModel will unlock processing when errors occur or connection state changes

    BackHandler {
        navController.popBackStack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Camera Preview (matches old XML layout - full screen black background)
        // Show camera always (except when connected) - allow scanning even while connecting
        // This lets users scan a different QR code if the current one fails
        if (hasCameraPermission && !isConnected) {
            CameraPreview(
                onQrCodeDetected = { qrCodeData ->
                    Log.d("QrScanner", "QR Code detected: $qrCodeData")
                    Log.d(
                        "QrScanner",
                        "isProcessingQrCode: $isProcessingQrCode, isConnecting: $isConnecting, isConnected: $isConnected"
                    )
                    // Pause callbacks while processing - only process if not already processing and not connected
                    if (!isProcessingQrCode && !isConnected) {
                        Log.d("QrScanner", "Processing QR code: $qrCodeData - locking processing")
                        // ViewModel will lock processing in handleQrCodeScanned
                        viewModel.handleQrCodeScanned(qrCodeData)
                    } else {
                        Log.d(
                            "QrScanner",
                            "Skipping QR code - processing: $isProcessingQrCode, connected: $isConnected"
                        )
                    }
                },
                lifecycleOwner = lifecycleOwner
            )

            // Scanning frame overlay (semi-transparent black outline around scanner view)
            // Show frame when not connected (allow scanning even while connecting)
            if (!isConnected) {
                ScanningFrameOverlay()
            }
        }

        // Top instruction text (matches old XML - white text, bold, centered at top)
        Text(
            text = context.getString(R.string.scan_qr_code_instruction),
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 48.dp)
                .padding(horizontal = 24.dp)
        )

        // Gallery button at bottom (fully rounded, semi-transparent background)
        if (!isConnected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 72.dp)
                    .size(56.dp)
                    .background(
                        color = Color.White.copy(alpha = 0.3f),
                        shape = CircleShape
                    )
                    .clickable { imagePickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = context.getString(R.string.select_from_gallery),
                    modifier = Modifier.size(28.dp),
                    tint = Color.White
                )
            }
        }

        // Connecting Overlay (matches old XML - semi-transparent black background)
        if (isConnecting) {
            ConnectingOverlay(message = "Connecting...")
        }

        if (connectionError != null && !isConnecting) {
            ErrorOverlay(
                message = connectionError ?: "An error occurred",
                onRetry = {
                    viewModel.clearError()
                },
                onDismiss = {
                    viewModel.clearError()
                }
            )
        }

        if (isConnected) {
            SuccessOverlay(
                message = "Connected successfully!",
                onDismiss = { navController.popBackStack() }
            )
        }

        // Camera Permission Rationale Dialog
        if (showPermissionRationale && !hasCameraPermission) {
            PermissionRationaleDialog(
                onDismiss = {
                    showPermissionRationale = false
                    navController.popBackStack()
                },
                onRequestPermission = {
                    showPermissionRationale = false
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            )
        }
    }
}

@Composable
private fun PermissionRationaleDialog(
    onDismiss: () -> Unit,
    onRequestPermission: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Camera Permission Required",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = "Camera permission is required to scan QR codes. Please grant camera permission to continue.",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(onClick = onRequestPermission) {
                Text("Grant Permission")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun CameraPreview(
    onQrCodeDetected: (String) -> Unit,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner
) {
    val context = LocalContext.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    var preview by remember { mutableStateOf<Preview?>(null) }
    var imageAnalysis by remember { mutableStateOf<ImageAnalysis?>(null) }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val executor = Executors.newSingleThreadExecutor()

            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()

                // Preview
                preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                // Image Analysis for QR code detection
                imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { analysis ->
                        analysis.setAnalyzer(executor) { imageProxy ->
                            processImageProxy(imageProxy) { qrCodeData ->
                                // Process on main thread
                                android.os.Handler(android.os.Looper.getMainLooper()).post {
                                    onQrCodeDetected(qrCodeData)
                                }
                            }
                        }
                    }

                // Bind to lifecycle
                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageAnalysis
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        },
        modifier = Modifier.fillMaxSize()
    )

    DisposableEffect(Unit) {
        onDispose {
            imageAnalysis?.clearAnalyzer()
            cameraProviderFuture.get().unbindAll()
        }
    }
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
private fun processImageProxy(
    imageProxy: ImageProxy,
    onQrCodeDetected: (String) -> Unit
) {
    val mediaImage = imageProxy.image
    if (mediaImage != null) {
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        val scanner = BarcodeScanning.getClient()

        scanner.process(image)
            .addOnSuccessListener { barcodes ->
                val qrCode = barcodes.firstOrNull { it.format == Barcode.FORMAT_QR_CODE }
                if (qrCode != null) {
                    Log.d("QrScanner", "ML Kit found QR code: ${qrCode.rawValue}")
                    qrCode.rawValue?.let { onQrCodeDetected(it) }
                }
            }
            .addOnFailureListener { }
            .addOnCompleteListener {
                imageProxy.close()
            }
    } else {
        imageProxy.close()
    }
}

@Composable
private fun ScanningFrameOverlay() {
    val frameSize = 280.dp

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val overlayWidth = maxWidth
        val overlayHeight = maxHeight

        val verticalPadding = (overlayHeight - frameSize) / 2
        val horizontalPadding = (overlayWidth - frameSize) / 2

        Box(modifier = Modifier.fillMaxSize()) {

            // Dimmed background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.1f))
            )

            // Top mask
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(verticalPadding)
                    .background(Color.Black.copy(alpha = 0.5f))
            )

            // Bottom mask
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(verticalPadding)
                    .background(Color.Black.copy(alpha = 0.5f))
            )

            // Left mask
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(horizontalPadding)
                    .height(frameSize)
                    .background(Color.Black.copy(alpha = 0.5f))
            )

            // Right mask
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(horizontalPadding)
                    .height(frameSize)
                    .background(Color.Black.copy(alpha = 0.5f))
            )

            // Frame corners
            Canvas(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(frameSize)
            ) {
                val cornerLength = 30.dp.toPx()
                val strokeWidth = 2.dp.toPx()

                val w = size.width
                val h = size.height
                val cap = StrokeCap.Round

                // Top-left
                drawLine(Color.White, Offset(0f, 0f), Offset(cornerLength, 0f), strokeWidth, cap)
                drawLine(Color.White, Offset(0f, 0f), Offset(0f, cornerLength), strokeWidth, cap)

                // Top-right
                drawLine(Color.White, Offset(w - cornerLength, 0f), Offset(w, 0f), strokeWidth, cap)
                drawLine(Color.White, Offset(w, 0f), Offset(w, cornerLength), strokeWidth, cap)

                // Bottom-left
                drawLine(Color.White, Offset(0f, h - cornerLength), Offset(0f, h), strokeWidth, cap)
                drawLine(Color.White, Offset(0f, h), Offset(cornerLength, h), strokeWidth, cap)

                // Bottom-right
                drawLine(Color.White, Offset(w - cornerLength, h), Offset(w, h), strokeWidth, cap)
                drawLine(Color.White, Offset(w, h - cornerLength), Offset(w, h), strokeWidth, cap)
            }
        }
    }
}

@Composable
private fun ConnectingOverlay(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ErrorOverlay(
    message: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(24.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Error",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Button(
                    onClick = onRetry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = "OK",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun SuccessOverlay(
    message: String,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(24.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
