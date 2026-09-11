package com.onebingwa.app.worker.presentation

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

internal object QrImageDecoder {
    fun decode(context: Context, uri: Uri, onResult: (String?) -> Unit) {
        val scanner = BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build(),
        )
        try {
            val image = InputImage.fromFilePath(context, uri)
            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    val value = barcodes.firstOrNull()?.rawValue?.trim().orEmpty()
                    onResult(value.takeIf { it.isNotEmpty() })
                }
                .addOnFailureListener { onResult(null) }
                .addOnCompleteListener { scanner.close() }
        } catch (_: Exception) {
            scanner.close()
            onResult(null)
        }
    }
}
