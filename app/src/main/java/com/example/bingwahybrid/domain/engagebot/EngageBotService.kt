package com.example.bingwahybrid.domain.engagebot

interface EngageBotService {
    suspend fun processReply(senderPhone: String, message: String)
}