package com.example.bingwahybrid.services

import android.content.Context

interface SmsListener {
    fun onMessageReceived(message: String, sender: String, subscriptionId: Int)
}