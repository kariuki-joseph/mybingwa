package com.onebingwa.app.airtime.domain

import com.onebingwa.app.worker.domain.GroupMemberships

class AirtimeBalance private constructor(
    val amount: Double,
    val raw: String,
) {
    fun formatted(): String = raw.ifBlank { ZERO_RAW }

    companion object {
        private const val ZERO_RAW = "0.00"
        val ZERO: AirtimeBalance = AirtimeBalance(0.0, ZERO_RAW)
        private val NUMBER = Regex("""\d+(?:\.\d+)?""")

        fun create(measured: String, memberships: GroupMemberships): AirtimeBalance {
            val parsed = parse(measured)
            require(memberships.requiresUssdDial() || parsed == 0.0) {
                "AirtimeBalance cannot report a queried non-zero balance unless USSD dial is required"
            }
            if (!memberships.requiresUssdDial()) return ZERO
            return AirtimeBalance(parsed, measured.trim().ifBlank { ZERO_RAW })
        }

        fun reconstitute(stored: String): AirtimeBalance {
            val trimmed = stored.trim()
            return AirtimeBalance(parse(trimmed), trimmed.ifBlank { ZERO_RAW })
        }

        fun reportable(
            memberships: GroupMemberships,
            measured: () -> String,
        ): AirtimeBalance {
            if (!memberships.requiresUssdDial()) return ZERO
            val raw = measured()
            return AirtimeBalance(parse(raw), raw.trim().ifBlank { ZERO_RAW })
        }

        suspend fun query(
            memberships: GroupMemberships,
            fetch: suspend () -> String,
        ): AirtimeBalance {
            if (!memberships.requiresUssdDial()) return ZERO
            val raw = fetch()
            return AirtimeBalance(parse(raw), raw.trim().ifBlank { ZERO_RAW })
        }

        private fun parse(raw: String): Double {
            val match = NUMBER.find(raw.trim()) ?: return 0.0
            return match.value.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
        }
    }
}
