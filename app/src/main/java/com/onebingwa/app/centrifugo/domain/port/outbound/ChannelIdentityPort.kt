package com.onebingwa.app.centrifugo.domain.port.outbound

interface ChannelIdentityPort {
    suspend fun currentUserId(): String
}
