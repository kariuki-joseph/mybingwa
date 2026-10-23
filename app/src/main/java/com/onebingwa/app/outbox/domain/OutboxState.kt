package com.onebingwa.app.outbox.domain

enum class OutboxState {
    PENDING,
    SENT,
    REJECTED,
}
