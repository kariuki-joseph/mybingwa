package com.example.bingwahybrid.services

import java.util.UUID

interface UssdInterface {
    fun dialUssd(ussdCode: String, receiverPhone: String, amount: Int, transactionId: UUID)
}