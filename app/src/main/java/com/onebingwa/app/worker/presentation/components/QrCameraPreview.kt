package com.onebingwa.app.worker.presentation.components

import android.content.Context
import android.os.Looper
import android.util.Log
import android.util.Size
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

private const val TAG = "QrCameraPreview"

/** VGA is enough for QR and avoids dual high-res streams on low-end HALs. */
private val AnalysisResolution = Size(640, 480)

@Composable
fun QrCameraPreview(
    enabled: Boolean,
    onQr: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    DisposableEffect(lifecycleOwner, enabled) {
        if (!enabled) {
            return@DisposableEffect onDispose { }
        }
        val session = QrCameraSession(
            context = context,
            lifecycleOwner = lifecycleOwner,
            previewView = previewView,
            onQr = onQr,
        )
        session.start()
        onDispose { session.stop() }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}

/**
 * One CameraX bind per [LifecycleOwner]. [stop] unbinds before a later [start]
 * can run (including the async provider callback firing after dispose).
 */
private class QrCameraSession(
    context: Context,
    private val lifecycleOwner: LifecycleOwner,
    private val previewView: PreviewView,
    private val onQr: (String) -> Unit,
) {
    private val closed = AtomicBoolean(false)
    private val released = AtomicBoolean(false)
    private val handled = AtomicBoolean(false)
    private val mainExecutor: Executor = ContextCompat.getMainExecutor(context)
    private val analysisExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "qr-camera-analysis").apply { isDaemon = true }
    }
    private val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build(),
    )
    private val providerFuture = ProcessCameraProvider.getInstance(context)
    private var cameraProvider: ProcessCameraProvider? = null
    private var preview: Preview? = null
    private var analysis: ImageAnalysis? = null

    fun start() {
        providerFuture.addListener({ bindIfOpen() }, mainExecutor)
    }

    fun stop() {
        closed.set(true)
        if (Looper.myLooper() == Looper.getMainLooper()) {
            releaseNow()
        } else {
            mainExecutor.execute { releaseNow() }
        }
    }

    private fun bindIfOpen() {
        if (closed.get()) return
        try {
            val provider = providerFuture.get()
            cameraProvider = provider
            provider.unbindAll()
            if (closed.get()) return

            val previewUseCase = Preview.Builder().build().also { useCase ->
                useCase.surfaceProvider = previewView.surfaceProvider
            }
            val analysisUseCase = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setResolutionSelector(
                    ResolutionSelector.Builder()
                        .setResolutionStrategy(
                            ResolutionStrategy(
                                AnalysisResolution,
                                ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER,
                            ),
                        )
                        .build(),
                )
                .build()
            analysisUseCase.setAnalyzer(analysisExecutor, ::analyze)
            preview = previewUseCase
            analysis = analysisUseCase
            provider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                previewUseCase,
                analysisUseCase,
            )
            if (closed.get()) {
                releaseNow()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Camera bind failed", e)
        }
    }

    @OptIn(ExperimentalGetImage::class)
    private fun analyze(imageProxy: ImageProxy) {
        if (closed.get() || handled.get()) {
            imageProxy.close()
            return
        }
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }
        val image = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees,
        )
        scanner.process(image)
            .addOnSuccessListener { barcodes ->
                if (closed.get()) return@addOnSuccessListener
                val value = barcodes.firstOrNull()?.rawValue?.trim().orEmpty()
                if (value.isNotEmpty() && handled.compareAndSet(false, true)) {
                    stop()
                    onQr(value)
                }
            }
            .addOnCompleteListener { imageProxy.close() }
    }

    private fun releaseNow() {
        if (!released.compareAndSet(false, true)) return
        analysis?.clearAnalyzer()
        preview?.surfaceProvider = null
        runCatching { cameraProvider?.unbindAll() }
        runCatching { scanner.close() }
        analysisExecutor.shutdown()
        analysis = null
        preview = null
        cameraProvider = null
    }
}
