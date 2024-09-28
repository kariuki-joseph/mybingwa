package com.example.bingwahybrid.service.sms

interface SmsListener {
    fun onMessageReceived(message: String, sender: String, subscriptionId: Int)
}