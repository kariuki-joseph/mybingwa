package com.onebingwa.app.outbox.infrastructure.dto

import com.google.gson.annotations.SerializedName
import com.onebingwa.app.proguard.KeepApiModel

@KeepApiModel
data class OutboxPayload(
    val message: String? = null,
    val status: String? = null,
    @SerializedName("created_at")
    val createdAt: Long = System.currentTimeMillis(),
)
