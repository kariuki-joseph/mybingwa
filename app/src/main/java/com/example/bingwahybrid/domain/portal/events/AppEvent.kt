package com.example.bingwahybrid.domain.usecase.portal.events

sealed class AppEvent(val eventName: String) {
    data object Sync : AppEvent("app_state.changed")
}