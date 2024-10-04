package com.example.bingwahybrid.services

import com.example.bingwahybrid.data.models.TransactionDetails

interface SmsListener {
    fun onMessageReceived(transaction: TransactionDetails)
}