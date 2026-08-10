package com.onebingwa.app.devices.infrastructure

object UserFacingErrors {
    fun of(message: String?, fallback: String): String {
        val trimmed = message?.trim().orEmpty()
        return trimmed.ifBlank { fallback }
    }
}
