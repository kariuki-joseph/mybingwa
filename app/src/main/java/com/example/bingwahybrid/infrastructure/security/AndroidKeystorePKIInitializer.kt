package com.example.bingwahybrid.infrastructure.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Log
import com.example.bingwahybrid.domain.security.PKIInitializer
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.interfaces.RSAPublicKey
import java.util.Base64
import java.util.Calendar
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidKeystorePKIInitializer @Inject constructor() : PKIInitializer {

    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "hybrid_pki_key"
        private const val KEY_SIZE = 2048
        private const val KEY_VALIDITY_YEARS = 25
        private const val TAG = "PKIInitializer"
    }

    private val keyStore: KeyStore by lazy {
        KeyStore.getInstance(KEYSTORE_PROVIDER).apply {
            load(null)
        }
    }

    override fun ensureInitialized() {
        if (keyPairExists()) {
            logKeyProperties("existing")
            return
        }

        if (createKeyPairWithStrongBox()) {
            logKeyProperties("StrongBox")
            return
        }

        if (createKeyPairWithTEE()) {
            logKeyProperties("TEE")
            return
        }

        createKeyPairSoftwareBacked()
        logKeyProperties("Software")
    }

    private fun keyPairExists(): Boolean {
        return try {
            keyStore.containsAlias(KEY_ALIAS) && keyStore.getEntry(KEY_ALIAS, null) != null
        } catch (e: Exception) {
            false
        }
    }

    private fun createKeyPairWithStrongBox(): Boolean {
        return try {
            val keyPairGenerator = KeyPairGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_RSA,
                KEYSTORE_PROVIDER
            )

            val keyGenParameterSpec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
            )
                .setKeySize(KEY_SIZE)
                .setDigests(KeyProperties.DIGEST_SHA256)
                .setSignaturePaddings(KeyProperties.SIGNATURE_PADDING_RSA_PKCS1)
                .setIsStrongBoxBacked(true)
                .setKeyValidityStart(Date())
                .setKeyValidityEnd(
                    Calendar.getInstance().apply {
                        add(Calendar.YEAR, KEY_VALIDITY_YEARS)
                    }.time
                )
                .build()

            keyPairGenerator.initialize(keyGenParameterSpec)
            keyPairGenerator.generateKeyPair()
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun createKeyPairWithTEE(): Boolean {
        return try {
            val keyPairGenerator = KeyPairGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_RSA,
                KEYSTORE_PROVIDER
            )

            val keyGenParameterSpec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
            )
                .setKeySize(KEY_SIZE)
                .setDigests(KeyProperties.DIGEST_SHA256)
                .setSignaturePaddings(KeyProperties.SIGNATURE_PADDING_RSA_PKCS1)
                .setIsStrongBoxBacked(false)
                .setKeyValidityStart(Date())
                .setKeyValidityEnd(
                    Calendar.getInstance().apply {
                        add(Calendar.YEAR, KEY_VALIDITY_YEARS)
                    }.time
                )
                .build()

            keyPairGenerator.initialize(keyGenParameterSpec)
            keyPairGenerator.generateKeyPair()
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun createKeyPairSoftwareBacked() {
        try {
            val keyPairGenerator = KeyPairGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_RSA,
                KEYSTORE_PROVIDER
            )

            val keyGenParameterSpec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
            )
                .setKeySize(KEY_SIZE)
                .setDigests(KeyProperties.DIGEST_SHA256)
                .setSignaturePaddings(KeyProperties.SIGNATURE_PADDING_RSA_PKCS1)
                .setIsStrongBoxBacked(false)
                .setKeyValidityStart(Date())
                .setKeyValidityEnd(
                    Calendar.getInstance().apply {
                        add(Calendar.YEAR, KEY_VALIDITY_YEARS)
                    }.time
                )
                .build()

            keyPairGenerator.initialize(keyGenParameterSpec)
            keyPairGenerator.generateKeyPair()
        } catch (e: Exception) {
            throw RuntimeException("Failed to create software-backed key pair", e)
        }
    }

    private fun logKeyProperties(securityLevel: String) {
        try {
            val keyEntry = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.PrivateKeyEntry
                ?: return

            val publicKey = keyEntry.certificate.publicKey
            val rsaPublicKey = publicKey as? RSAPublicKey

            val keyInfo = buildString {
                appendLine("PKI Key Properties:")
                appendLine("  Alias: $KEY_ALIAS")
                appendLine("  Algorithm: ${publicKey.algorithm}")
                appendLine("  Format: ${publicKey.format}")
                appendLine("  Security Level: $securityLevel")
                if (rsaPublicKey != null) {
                    appendLine("  Key Size: ${rsaPublicKey.modulus.bitLength()} bits")
                    appendLine("  Modulus: ${rsaPublicKey.modulus.toString(16).take(64)}...")
                }
                appendLine("  Public Key (X.509 DER): ${Base64.getEncoder().encodeToString(publicKey.encoded).take(80)}...")
            }

            Log.i(TAG, keyInfo)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to log key properties", e)
        }
    }
}

