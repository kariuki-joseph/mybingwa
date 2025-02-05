package com.example.bingwahybrid.domain.repository

interface HybridConnectRepository {
    suspend fun generateConnectId(): String
}