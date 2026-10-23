package com.onebingwa.app.transactions.application.ports.outbound

class StaleAssignmentException(
    val commandId: String,
    val httpCode: Int = 409,
) : Exception("Stale lease for commandId=$commandId (HTTP $httpCode)")
