package com.onebingwa.app.data.mappers

import com.onebingwa.app.data.local.entity.AuthorizedSenderEntity
import com.onebingwa.app.domain.sms.model.AuthorizedSender

fun AuthorizedSenderEntity.toDomain(): AuthorizedSender {
    return AuthorizedSender(
        id = this.id,
        sender = this.sender
    )
}

fun AuthorizedSender.toEntity(): AuthorizedSenderEntity {
    return AuthorizedSenderEntity(
        id = this.id,
        sender = this.sender
    )
}
