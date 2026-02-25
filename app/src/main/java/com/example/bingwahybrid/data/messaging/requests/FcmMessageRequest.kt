package com.example.bingwahybrid.data.messaging.requests

data class FcmMessageRequest(
    val token: String,
    val payload: MessagePayloadDto
)

data class MessagePayloadDto(
    val source: SourceDto,
    val destination: DestinationDto,
    val payload: Map<String, Any?>
)

data class SourceDto(
    val connectId: String,
    val deviceId: String? = null
)

data class DestinationDto(
    val deviceId: String
)