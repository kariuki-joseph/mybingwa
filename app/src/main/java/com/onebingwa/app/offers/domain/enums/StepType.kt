package com.onebingwa.app.offers.domain.enums

enum class StepType(private val rawValue: String) {
    SELECT("SELECT"),
    INPUT("INPUT");

    companion object {
        fun fromString(value: String?): StepType? {
            if (value == null) return null

            return entries.firstOrNull {
                it.rawValue.equals(value.trim(), ignoreCase = true)
            }
        }
    }
}