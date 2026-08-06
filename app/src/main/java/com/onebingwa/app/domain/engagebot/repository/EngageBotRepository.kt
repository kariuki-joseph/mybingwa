package com.onebingwa.app.domain.engagebot.repository

import com.onebingwa.app.domain.engagebot.model.EngageBot

interface EngageBotRepository {
    suspend fun getEngageBot(): EngageBot
    suspend fun saveEngageBot(engageBot: EngageBot)
}