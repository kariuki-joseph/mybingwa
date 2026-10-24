package com.onebingwa.app.outbox.domain

class StaleCommandLeaseException(
    val commandId: String,
    val httpCode: Int = 409,
) : Exception("Stale lease for commandId=$commandId (HTTP $httpCode)")
