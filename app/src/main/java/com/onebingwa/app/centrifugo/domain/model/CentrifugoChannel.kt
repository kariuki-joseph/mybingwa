package com.onebingwa.app.centrifugo.domain.model

import com.onebingwa.app.devices.domain.model.DeviceId
import java.util.Locale

/**
 * Centrifugo channel names are case-sensitive on the wire.
 * Always lowercase with [Locale.ROOT] so mixed-case wire names match the canonical channel.
 */
object CentrifugoChannel {
    const val PUBLIC = "public"

    fun normalize(channel: String): String =
        channel.trim().lowercase(Locale.ROOT)

    fun device(deviceId: DeviceId): String = deviceId.toChannel()

    fun notifications(userId: String): String = normalize("notifications:$userId")
}
