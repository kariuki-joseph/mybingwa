package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.EnhancedAutoReplyEntity
import com.example.bingwahybrid.domain.model.AutoReply

fun EnhancedAutoReplyEntity.toDomain(): AutoReply {
    return AutoReply(
        id = id,
        title = title,
        type = type,
        message = message,
        isActive = isActive,
        amount = amount,
    )
}