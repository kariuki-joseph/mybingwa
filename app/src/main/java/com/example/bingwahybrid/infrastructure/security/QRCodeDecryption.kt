package com.example.bingwahybrid.infrastructure.security

import java.security.MessageDigest
import java.util.Base64
import java.util.IllegalFormatException
import javax.crypto.BadPaddingException
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object QRCodeDecryption {
    private const val TRANSFORMATION = "AES/CBC/PKCS5Padding"
    private const val IV_SIZE = 16
    private const val SECRET_KEY = "HybridConnect2025SecretKey"

    fun decrypt(encryptedText: String): String {
        try {
            val combined = Base64.getDecoder().decode(encryptedText)

            if (combined.size < IV_SIZE) {
                throw IllegalArgumentException("Invalid QR code format: data too short")
            }

            val iv = ByteArray(IV_SIZE).apply {
                System.arraycopy(combined, 0, this, 0, IV_SIZE)
            }

            val encryptedBytes = ByteArray(combined.size - IV_SIZE).apply {
                System.arraycopy(combined, IV_SIZE, this, 0, size)
            }

            val cipher = Cipher.getInstance(TRANSFORMATION).apply {
                init(Cipher.DECRYPT_MODE, generateKey(), IvParameterSpec(iv))
            }

            return String(cipher.doFinal(encryptedBytes), Charsets.UTF_8)
        } catch (e: BadPaddingException) {
            throw Exception("Invalid QR code. The decryption key may be incorrect or the QR code is corrupted.")
        } catch (e: IllegalArgumentException) {
            throw Exception("Invalid QR code format: ${e.message}")
        } catch (e: IllegalFormatException) {
            throw Exception("Invalid QR code format: Unable to decode Base64 data.")
        } catch (e: Exception) {
            throw Exception("Failed to decrypt QR code: ${e.message ?: "Unknown error"}")
        }
    }

    private fun generateKey(): SecretKeySpec {
        val hash = MessageDigest.getInstance("SHA-256")
            .digest(SECRET_KEY.toByteArray(Charsets.UTF_8))
        return SecretKeySpec(hash, "AES")
    }
}