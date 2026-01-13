package com.example.bingwahybrid.data.engagebot.repository

import com.example.bingwahybrid.data.engagebot.dao.EngageBotDao
import com.example.bingwahybrid.data.engagebot.mappers.toDomain
import com.example.bingwahybrid.data.engagebot.mappers.toEntity
import com.example.bingwahybrid.domain.engagebot.model.EngageBot
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotRepository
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