package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.AutoReplyEntity
import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.model.AutoReply

fun AutoReplyEntity.toDomain(): AutoReply {
    return AutoReply(
        title = title,
        type = AutoReplyType.valueOf(type),
        message = message,
        isActive = isActive
    )
}