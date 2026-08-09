package com.onebingwa.app.centrifugo.domain.model

import com.google.gson.JsonObject

data class CommandContext(
    val channel: String,
    val command: String,
    val data: JsonObject?,
    val rawJson: String,
)
