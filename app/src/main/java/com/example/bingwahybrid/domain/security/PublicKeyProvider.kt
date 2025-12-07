package com.example.bingwahybrid.domain.security

interface PublicKeyProvider {
    fun getLocalPublicKey(): ByteArray
    fun getLocalPublicKeyAsString(): String
}