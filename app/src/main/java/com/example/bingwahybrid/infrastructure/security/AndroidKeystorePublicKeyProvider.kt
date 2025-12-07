package com.example.bingwahybrid.infrastructure.security

import com.example.bingwahybrid.domain.security.PublicKeyProvider
import java.security.KeyStore
import java.security.PublicKey
import java.security.interfaces.RSAPublicKey
import java.util.Base64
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

    override fun getLocalPublicKeyAsString(): String {
        val publicKeyBytes = getLocalPublicKey()
        return Base64.getEncoder().encodeToString(publicKeyBytes)
    }
}

