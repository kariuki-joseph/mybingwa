package com.example.bingwahybrid.domain.model

/**
 * Domain model for enhanced auto replies
 */
data class EnhancedAutoReply(
    val id: Long = 0,
    val title: String,
    val message: String,
    val isActive: Boolean = false
)
