package com.example.bingwahybrid.domain.messaging.model

data class RemoteMessage(
    val source: Source,
    val destination: Destination,
    val payload: Map<String, Any?>,
)

data class Source(
    val connectId: String,
    val deviceId: String,
)

data class Destination(
    val deviceId: String,
)