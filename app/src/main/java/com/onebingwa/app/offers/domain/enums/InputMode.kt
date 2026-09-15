package com.onebingwa.app.offers.domain.enums

enum class InputMode(private val rawValue: String) {
    STATIC("STATIC"),
    DYNAMIC("DYNAMIC");

    companion object {
        fun fromString(value: String?): InputMode? {
            if (value == null) return null
            return entries.firstOrNull {
                it.rawValue.equals(value.trim(), ignoreCase = true)
            }
        }
    }
}