package com.example.bingwahybrid.data.models

interface SmsMessage {
    val senderName: String
    val senderPhone: String
    val amount: Int
    val message: String
    val time: Long
}