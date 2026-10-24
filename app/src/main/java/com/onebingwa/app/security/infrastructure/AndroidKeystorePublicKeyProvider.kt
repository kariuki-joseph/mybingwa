package com.onebingwa.app.security.infrastructure

import android.util.Base64
import android.util.Log
import com.onebingwa.app.security.domain.PublicKeyProvider
import com.onebingwa.app.domain.utils.Constants
import java.security.KeyStore
import java.security.PublicKey
import java.security.interfaces.RSAPublicKey
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidKeystorePublicKeyProvider @Inject constructor() : PublicKeyProvider {

    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "hybrid_pki_key"
    }

    private val keyStore: KeyStore by lazy {
        KeyStore.getInstance(KEYSTORE_PROVIDER).apply {
            load(null)
        }
    }

    override fun getLocalPublicKey(): ByteArray {
        val keyEntry = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.PrivateKeyEntry
            ?: throw IllegalStateException("PKI key pair not found. Ensure PKI is initialized first.")

        val publicKey: PublicKey = keyEntry.certificate.publicKey

        if (publicKey !is RSAPublicKey) {
            throw IllegalStateException("Expected RSA public key, but found ${publicKey.algorithm}")
        }

        return publicKey.encoded
    }

    override fun getLocalPublicKeyString(): String =
        Base64.encodeToString(getLocalPublicKey(), Base64.NO_WRAP)

    override fun getServerPublicKey(): ByteArray? {
        return try {
            val pemString = String(Base64.decode(Constants.HYBRID_PUBLIC_KEY, Base64.NO_WRAP), Charsets.UTF_8)
            val pemContent = pemString
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replace("\n", "")
                .replace("\r", "")
                .trim()
            
            Base64.decode(pemContent, Base64.NO_WRAP)
        } catch (e: Exception) {
            Log.e("PublicKeyProvider", "Error loading server public key from base64 PEM", e)
            null
        }
    }
}

