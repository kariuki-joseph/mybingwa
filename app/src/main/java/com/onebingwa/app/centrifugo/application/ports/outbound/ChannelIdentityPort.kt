package com.onebingwa.app.centrifugo.application.ports.outbound

interface ChannelIdentityPort {
    suspend fun currentUserId(): String
}
