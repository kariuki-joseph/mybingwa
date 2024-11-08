package com.example.bingwahybrid.domain.services.interfaces

interface MessageValidator {
    fun validate(sender: String, subscriptionId: Int, message: String)
}