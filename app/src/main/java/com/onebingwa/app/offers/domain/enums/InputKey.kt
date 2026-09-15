package com.onebingwa.app.offers.domain.enums

enum class InputKey(val rawValue: String) {
    BH("BH"),
    AMT("AMT");

    companion object {
        fun fromString(value: String?): InputKey? {
            if (value == null) return null
            return entries.firstOrNull {
                it.rawValue.equals(value.trim(), ignoreCase = true)
            }
        }
    }
}