package com.onebingwa.app.apikeys.infrastructure

object UserFacingErrors {
    fun of(message: String?, fallback: String): String {
        val trimmed = message?.trim().orEmpty()
        return trimmed.ifBlank { fallback }
    }
}
