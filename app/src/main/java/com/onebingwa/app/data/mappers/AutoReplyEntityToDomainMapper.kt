package com.onebingwa.app.data.mappers

import com.onebingwa.app.data.local.entity.EnhancedAutoReplyEntity
import com.onebingwa.app.domain.model.AutoReply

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