package com.example.bingwahybrid.domain.engagebot.repository

import com.example.bingwahybrid.domain.engagebot.model.EngageBot

interface EngageBotRepository {
    suspend fun getEngageBot(): EngageBot
    suspend fun saveEngageBot(engageBot: EngageBot)
}