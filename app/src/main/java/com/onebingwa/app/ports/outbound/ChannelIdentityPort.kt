package com.onebingwa.app.ports.outbound

interface ChannelIdentityPort {
    suspend fun currentUserId(): String
}
