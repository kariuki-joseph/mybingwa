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
    PENDING_AWAITING_COMMISSION,
    ENGAGE_BOT_ACTIVE;

    companion object {
        fun fromString(value: String?): TransactionStatus? {
            return if (value == null) {
                null
            } else {
                try {
                    enumValueOf<TransactionStatus>(value.uppercase())
                } catch (e: IllegalArgumentException) {
                    null
                }
            }
        }
    }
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
    TransactionStatus.ENGAGE_BOT_ACTIVE -> true
    TransactionStatus.PENDING_AWAITING_COMMISSION -> true
}

fun TransactionStatus.isFailed(): Boolean = when (this) {
    TransactionStatus.FAILED,
    TransactionStatus.FAILED_ALREADY_RECOMMENDED -> true

    else -> false
}

fun TransactionStatus.isSuccessful(): Boolean = when (this) {
    TransactionStatus.SUCCESS,
    TransactionStatus.PENDING_AWAITING_COMMISSION -> true

    else -> false
}