package com.example.bingwahybrid.domain.messaging.model

import com.google.gson.annotations.SerializedName
import kotlin.jvm.Transient

@ConsistentCopyVisibility
data class DeviceMessage private constructor(

    @SerializedName("event")
    val event: String,

    @SerializedName("source")
    val source: Source,

    @SerializedName("destination")
    val destination: Destination,

    @SerializedName("payload")
    val payload: Map<String, Any?>
) {

    data class Source(
        @SerializedName("deviceId")
        val deviceId: String,

        @SerializedName("connectId")
        val connectId: String
    )

    data class Destination(
        @SerializedName("deviceId")
        val deviceId: String,

        @Transient
        val fcmToken: String? = null
    )

    class Builder {
        private var event: String? = null
        private var source: Source? = null
        private var destination: Destination? = null
        private val payload: MutableMap<String, Any?> = mutableMapOf()

        fun event(event: String) = apply { this.event = event }

        fun source(deviceId: String, connectId: String = deviceId) = apply {
            this.source = Source(connectId = connectId, deviceId = deviceId)
        }

        fun destination(deviceId: String, fcmToken: String? = null) = apply {
            this.destination = Destination(deviceId = deviceId, fcmToken = fcmToken)
        }

        fun payload(payload: Map<String, Any?>) = apply {
            this.payload.clear()
            this.payload.putAll(payload)
        }

        fun addPayload(key: String, value: Any?) = apply { this.payload[key] = value }

        fun build(): DeviceMessage {
            requireNotNull(event) { "Event is required" }
            requireNotNull(source) { "Source is required" }
            requireNotNull(destination) { "Destination is required" }

            return DeviceMessage(
                event = event!!,
                source = source!!,
                destination = destination!!,
                payload = payload.toMap()
            )
        }
    }
}