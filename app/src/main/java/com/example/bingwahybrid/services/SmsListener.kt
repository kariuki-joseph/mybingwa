package com.example.bingwahybrid.services

interface SmsListener {
    fun onMessageReceived(message: String, sender: String, subscriptionId: Int)
}