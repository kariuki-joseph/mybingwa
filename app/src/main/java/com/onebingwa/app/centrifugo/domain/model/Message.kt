package com.onebingwa.app.centrifugo.domain.model

data class Message(
    val channel: String,
    val command: String?,
    val payloadJson: String?,
    val rawJson: String,
)