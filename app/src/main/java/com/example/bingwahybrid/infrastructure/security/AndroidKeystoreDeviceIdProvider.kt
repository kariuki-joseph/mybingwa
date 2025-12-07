package com.example.bingwahybrid.infrastructure.security

import com.example.bingwahybrid.domain.security.DeviceIdProvider
import com.example.bingwahybrid.domain.security.PublicKeyProvider
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidKeystoreDeviceIdProvider @Inject constructor(
    private val publicKeyProvider: PublicKeyProvider
) : DeviceIdProvider {

    override fun getDeviceId(): String {
        val publicKeyBytes = publicKeyProvider.getLocalPublicKey()
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(publicKeyBytes)
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}

