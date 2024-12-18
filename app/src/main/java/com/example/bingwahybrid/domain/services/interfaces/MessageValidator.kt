package com.example.bingwahybrid.domain.services.interfaces

interface MessageValidator {
    suspend fun validate(sender: String, subscriptionId: Int, message: String)
}