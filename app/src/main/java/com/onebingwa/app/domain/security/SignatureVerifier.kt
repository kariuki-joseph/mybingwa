package com.onebingwa.app.domain.security

interface SignatureVerifier {
    fun <T> verify(data: T, signature: String, publicKey: ByteArray): Boolean
}