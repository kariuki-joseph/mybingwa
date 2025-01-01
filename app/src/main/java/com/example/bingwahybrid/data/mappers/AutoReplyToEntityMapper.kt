package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.AutoReplyEntity
import com.example.bingwahybrid.domain.model.AutoReply

fun AutoReply.toEntity(): AutoReplyEntity {
    return AutoReplyEntity(
        title = title,
        type = type.name,
        message = message,
        isActive = isActive
    )
}