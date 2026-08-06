package com.onebingwa.app.domain.hybridconnect

interface OnHybridConnectMessageListener {
    fun setOnMessageReceivedListener(listener: (mpesaMessage: String) -> Unit)
}