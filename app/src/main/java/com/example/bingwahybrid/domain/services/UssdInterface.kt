package com.example.bingwahybrid.domain.services

import java.util.UUID

interface UssdInterface {
    suspend fun dialUssd(ussdCode: String, receiverPhone: String, transactionId: UUID)
    suspend fun dialUssd(ussdCode: String, receiverPhone: String, transactionId: UUID, time: Long)
}