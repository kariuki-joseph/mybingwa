package com.onebingwa.app.engagebot.domain.repository

import com.onebingwa.app.engagebot.domain.model.EngageBot

interface EngageBotRepository {
    suspend fun getEngageBot(): EngageBot
    suspend fun saveEngageBot(engageBot: EngageBot)
}