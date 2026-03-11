package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.AuthorizedSenderEntity
import com.example.bingwahybrid.domain.sms.model.AuthorizedSender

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
