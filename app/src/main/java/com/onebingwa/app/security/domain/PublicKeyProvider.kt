package com.onebingwa.app.security.domain

interface PublicKeyProvider {
    fun getLocalPublicKey(): ByteArray
    fun getServerPublicKey(): ByteArray?
}