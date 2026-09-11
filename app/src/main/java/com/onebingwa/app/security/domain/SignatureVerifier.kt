package com.onebingwa.app.security.domain

interface SignatureVerifier {
    fun <T> verify(data: T, signature: String, publicKey: ByteArray): Boolean
}