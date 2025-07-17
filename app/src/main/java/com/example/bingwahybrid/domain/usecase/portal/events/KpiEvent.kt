package com.example.bingwahybrid.domain.usecase.portal.events

sealed class KpiEvent(val eventName: String) {
    data object Sync : KpiEvent("kpi.sync.ack")
}