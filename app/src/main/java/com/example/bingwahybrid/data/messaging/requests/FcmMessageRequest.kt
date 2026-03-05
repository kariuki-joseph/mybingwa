package com.example.bingwahybrid.data.messaging.requests

import com.google.gson.annotations.SerializedName

data class FcmMessageRequest(
    @SerializedName("token")
    val token: String,

    @SerializedName("message")
    val message: MessagePayloadDto
)

data class MessagePayloadDto(
    @SerializedName("event")
    val event: String,

    @SerializedName("source")
    val source: SourceDto,

    @SerializedName("destination")
    val destination: DestinationDto,

    @SerializedName("payload")
    val payload: Map<String, Any?>
)

data class SourceDto(
    @SerializedName("deviceId")
    val deviceId: String,
    @SerializedName("connectId")
    val connectId: String,
)

data class DestinationDto(
    @SerializedName("deviceId")
    val deviceId: String
)