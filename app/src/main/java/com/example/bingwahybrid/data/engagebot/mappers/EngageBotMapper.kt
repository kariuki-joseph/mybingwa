package com.example.bingwahybrid.data.engagebot.mappers

import com.example.bingwahybrid.data.engagebot.entities.EngageBotEntity
import com.example.bingwahybrid.domain.engagebot.model.EngageBot
import com.example.bingwahybrid.domain.engagebot.model.EngageBotDefaults

fun EngageBot.toEntity() = EngageBotEntity(
    id = 0,
    isActive = this.isActive,
    engageMessage = this.engageMessage,
    successResponse = this.successResponse,
    invalidInputResponse = this.invalidInputResponse,
    sessionTimeoutResponse = this.sessionTimeoutResponse,
    sessionTimeoutMins = this.sessionTimeoutMins,
)

fun EngageBotEntity.toDomain() = EngageBot(
    isActive = this.isActive ?: false,
    engageMessage = this.engageMessage ?: EngageBotDefaults.ENGAGE_MESSAGE,
    successResponse = this.successResponse ?: EngageBotDefaults.SUCCESS_RESPONSE,
    invalidInputResponse = this.invalidInputResponse ?: EngageBotDefaults.INVALID_INPUT_RESPONSE,
    sessionTimeoutResponse = this.sessionTimeoutResponse
        ?: EngageBotDefaults.SESSION_TIMEOUT_RESPONSE,
    sessionTimeoutMins = this.sessionTimeoutMins ?: EngageBotDefaults.SESSION_TIMEOUT_MINS,
)