package com.example.bingwahybrid.infrastructure.messaging.handlers.contract

import com.example.bingwahybrid.domain.messaging.model.DeviceMessage

interface FcmMessageHandler {
    fun getSupportedEvents(): Set<String>
    
    fun handleMessage(message: DeviceMessage): Boolean
}