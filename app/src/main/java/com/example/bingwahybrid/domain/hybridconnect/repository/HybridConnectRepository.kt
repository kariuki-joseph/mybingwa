package com.example.bingwahybrid.domain.hybridconnect.repository

interface HybridConnectRepository {
    suspend fun generateConnectId(): String
}