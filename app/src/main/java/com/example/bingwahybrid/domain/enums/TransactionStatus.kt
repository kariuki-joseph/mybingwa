package com.example.bingwahybrid.domain.enums

enum class TransactionStatus {
    UNMATCHED,
    SCHEDULED,
    PROCESSING,
    SUCCESS,
    FAILED,
    FAILED_ALREADY_RECOMMENDED,
    FAILED_OFFER_DEACTIVATED,
    RESCHEDULED,
    PAUSED,
    BLOCKED,
}

fun TransactionStatus.isTerminal(): Boolean = when (this) {
    TransactionStatus.SCHEDULED -> false
    TransactionStatus.PROCESSING -> false
    TransactionStatus.UNMATCHED -> true
    TransactionStatus.RESCHEDULED -> true
    TransactionStatus.PAUSED -> true
    TransactionStatus.SUCCESS -> true
    TransactionStatus.FAILED -> true
    TransactionStatus.FAILED_ALREADY_RECOMMENDED -> true
    TransactionStatus.FAILED_OFFER_DEACTIVATED -> true
    TransactionStatus.BLOCKED -> true
}

fun TransactionStatus.isFailed(): Boolean = when (this) {
    TransactionStatus.FAILED,
    TransactionStatus.FAILED_ALREADY_RECOMMENDED,
    TransactionStatus.FAILED_OFFER_DEACTIVATED -> true
    else -> false
}