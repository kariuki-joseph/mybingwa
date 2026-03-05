package com.example.bingwahybrid.domain.messaging.model

import com.google.gson.Gson
import com.google.gson.JsonObject

class DeviceMessageParser(
    private val gson: Gson = Gson()
) {
    fun parse(jsonString: String): DeviceMessage {
        return gson.fromJson(jsonString, DeviceMessage::class.java)
    }

    fun toJsonString(message: DeviceMessage): String {
        val jsonObject = JsonObject().apply {
            addProperty("event", message.event)

            add("source", JsonObject().apply {
                addProperty("deviceId", message.source.deviceId)
                addProperty("connectId", message.source.connectId)
            })

            add("destination", JsonObject().apply {
                addProperty("deviceId", message.destination.deviceId)
            })

            val payloadObj = JsonObject()
            message.payload.forEach { (key, value) ->
                when (value) {
                    null -> payloadObj.add(key, null)
                    is String -> payloadObj.addProperty(key, value)
                    is Number -> payloadObj.addProperty(key, value)
                    is Boolean -> payloadObj.addProperty(key, value)
                    else -> payloadObj.add(key, gson.toJsonTree(value))
                }
            }

            add("payload", payloadObj)
        }

        return gson.toJson(jsonObject)
    }
}