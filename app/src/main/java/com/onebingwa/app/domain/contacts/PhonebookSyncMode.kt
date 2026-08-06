package com.onebingwa.app.domain.contacts

enum class PhonebookSyncMode {
    /** Hash-compare against ledger; skip unchanged rows. */
    Delta,

    /** Re-evaluate every device row (still uses hash to skip redundant DB writes where unchanged). */
    Full,
}
