package com.example.bingwahybrid.services

import java.util.UUID

interface UssdInterface {
    fun dialUssd(ussdCode: String, receiverPhone: String, transactionId: UUID)
    fun dialUssd(ussdCode: String, receiverPhone: String, transactionId: UUID, time: Long)
}