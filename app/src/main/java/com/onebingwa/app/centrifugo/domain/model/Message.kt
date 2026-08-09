package com.onebingwa.app.centrifugo.domain.model

data class Message(
    val channel: String,
    val command: String?,
    val dataJson: String?,
    val rawJson: String,
)
