package com.example.bingwahybrid.domain.model

import com.example.bingwahybrid.domain.enums.AutoReplyType

data class AutoReply(
    val title: String,
    val type: AutoReplyType,
    val message: String,
    val isActive: Boolean = false
)