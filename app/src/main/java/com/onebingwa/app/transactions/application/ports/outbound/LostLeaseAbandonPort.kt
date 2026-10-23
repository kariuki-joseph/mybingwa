package com.onebingwa.app.transactions.application.ports.outbound

fun interface LostLeaseAbandonPort {
    suspend fun abandon(commandId: String)

    companion object {
        const val MESSAGE = "Assignment lease lost"
    }
}
