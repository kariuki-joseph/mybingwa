package com.onebingwa.app.engagebot.infrastructure.repository

import com.onebingwa.app.engagebot.infrastructure.dao.EngageBotDao
import com.onebingwa.app.engagebot.infrastructure.mappers.toDomain
import com.onebingwa.app.engagebot.infrastructure.mappers.toEntity
import com.onebingwa.app.engagebot.domain.model.EngageBot
import com.onebingwa.app.engagebot.domain.repository.EngageBotRepository
import java.lang.Exception
import javax.inject.Inject

class EngageBotRepositoryImpl @Inject constructor(
    private val engageBotDao: EngageBotDao
) : EngageBotRepository {
    override suspend fun getEngageBot(): EngageBot {
        try {
            val entity = engageBotDao.getEngageBot()
            return entity?.toDomain() ?: EngageBot(isActive = true)
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun saveEngageBot(engageBot: EngageBot) {
        try {
            engageBotDao.upsert(engageBot.toEntity())
        } catch (e: Exception) {
            throw e
        }
    }
}