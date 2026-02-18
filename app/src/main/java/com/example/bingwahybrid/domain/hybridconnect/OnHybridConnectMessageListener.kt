package com.example.bingwahybrid.domain.hybridconnect

interface OnHybridConnectMessageListener {
    fun setOnMessageReceivedListener(listener: (mpesaMessage: String) -> Unit)
}