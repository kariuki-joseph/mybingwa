package com.onebingwa.app.security.domain

interface PublicKeyProvider {
    fun getLocalPublicKey(): ByteArray
    /** Base64 (NO_WRAP) of the local X.509 DER public key — claim/enroll wire value. */
    fun getLocalPublicKeyString(): String
    fun getServerPublicKey(): ByteArray?
}