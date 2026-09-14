package com.onebingwa.app.centrifugo.domain.model

import java.util.Locale

object CentrifugoChannel {

    fun normalize(channel: String): String =
        channel.trim().lowercase(Locale.ROOT)

    fun public(): String = "public"

    fun device(deviceId: String): String = normalize("device:$deviceId")

    fun notifications(userId: String): String = normalize("notifications:$userId")
}
