package com.example.bingwahybrid.domain.engagebot.model

data class EngageBot(
    val isActive: Boolean = true,
    val engageMessage: String = EngageBotDefaults.ENGAGE_MESSAGE,
    val successResponse: String = EngageBotDefaults.SUCCESS_RESPONSE,
    val invalidInputResponse: String = EngageBotDefaults.INVALID_INPUT_RESPONSE,
    val sessionTimeoutResponse: String = EngageBotDefaults.SESSION_TIMEOUT_RESPONSE,
    val sessionTimeoutMins: Int = EngageBotDefaults.SESSION_TIMEOUT_MINS,
)