package com.onebingwa.app.data.engagebot.repository

import com.onebingwa.app.data.engagebot.dao.EngageBotDao
import com.onebingwa.app.data.engagebot.mappers.toDomain
import com.onebingwa.app.data.engagebot.mappers.toEntity
import com.onebingwa.app.domain.engagebot.model.EngageBot
import com.onebingwa.app.domain.engagebot.repository.EngageBotRepository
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