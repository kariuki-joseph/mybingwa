package com.example.bingwahybrid.domain.enums

enum class TransactionStatus {
    UNMATCHED,
    SCHEDULED,
    PROCESSING,
    SUCCESS,
    FAILED,
    RESCHEDULED,
    PAUSED,
    BLOCKED,
    FAILED_OFFER_DEACTIVATED,
}