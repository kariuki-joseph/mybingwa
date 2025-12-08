package com.example.bingwahybrid.domain.security

interface SignatureVerifier {
    fun verify(data: ByteArray, signature: ByteArray, publicKey: ByteArray): Boolean
}