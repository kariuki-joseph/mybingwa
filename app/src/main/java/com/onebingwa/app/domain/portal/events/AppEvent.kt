package com.onebingwa.app.domain.portal.events

sealed class AppEvent(val eventName: String) {
    data object Sync : AppEvent("app_state.changed")
}