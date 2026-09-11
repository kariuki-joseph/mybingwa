package com.onebingwa.app.messaging.infrastructure.handlers.contract

import com.onebingwa.app.messaging.domain.model.DeviceMessage

interface FcmMessageHandler {
    fun getSupportedEvents(): Set<String>
    
    fun handleMessage(message: DeviceMessage): Boolean
}