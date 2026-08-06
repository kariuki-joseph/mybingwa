package com.onebingwa.app.domain.security

interface PublicKeyProvider {
    fun getLocalPublicKey(): ByteArray
    fun getServerPublicKey(): ByteArray?
}