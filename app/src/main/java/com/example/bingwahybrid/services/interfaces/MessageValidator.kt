package com.example.bingwahybrid.services.interfaces

interface MessageValidator {
    fun validate(sender: String, subscriptionId: Int, message: String)
}