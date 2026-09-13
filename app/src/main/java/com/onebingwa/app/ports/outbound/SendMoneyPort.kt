package com.onebingwa.app.ports.outbound

interface SendMoneyPort {
    suspend fun send(
        offerCode: String,
        phone: String,
        amount: Int,
        transferId: String,
    )
}
