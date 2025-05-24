package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.EnhancedAutoReplyEntity
import com.example.bingwahybrid.domain.model.AutoReply

fun AutoReply.toEntity(): EnhancedAutoReplyEntity {
    return EnhancedAutoReplyEntity(
        title = title,
        type = type,
        message = message,
        isActive = isActive,
        amount = amount,
    )
}