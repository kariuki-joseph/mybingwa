package com.example.bingwahybrid.domain.enums

enum class AppState {
    STATE_RUNNING,
    STATE_PAUSED,
    STATE_STOPPED;

    companion object {
        fun fromString(value: String): AppState =
            entries.find { it.name.equals(value, ignoreCase = true) }
                ?: throw IllegalArgumentException("No AppState with name '$value'")
    }
}