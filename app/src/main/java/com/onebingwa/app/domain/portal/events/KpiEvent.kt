package com.onebingwa.app.domain.portal.events

sealed class KpiEvent(val eventName: String) {
    data object Sync : KpiEvent("kpi.sync.ack")
}