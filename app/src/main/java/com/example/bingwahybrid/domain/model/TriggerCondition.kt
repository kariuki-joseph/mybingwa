package com.example.bingwahybrid.domain.model

/**
 * Domain model for trigger conditions
 */
data class TriggerCondition(
    val id: Long = 0,
    val type: String,
    val value: String?,
    val autoReplyId: Long
)
