package com.example.bingwahybrid.domain.services

import java.util.UUID

interface UssdInterface {
    suspend fun dialUssd(ussdCode: String, transactionId: UUID, time: Long)
}