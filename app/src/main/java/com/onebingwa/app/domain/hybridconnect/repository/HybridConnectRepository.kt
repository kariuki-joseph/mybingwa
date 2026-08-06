package com.onebingwa.app.domain.hybridconnect.repository

interface HybridConnectRepository {
    suspend fun generateConnectId(): String
}