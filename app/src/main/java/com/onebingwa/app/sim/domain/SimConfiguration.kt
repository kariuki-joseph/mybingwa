package com.onebingwa.app.sim.domain

object SimConfiguration {
    const val EMPTY = "none"

    data class Identity(
        val slot: Int,
        val subscriptionId: Int,
        val iccId: String? = null,
    )

    fun fingerprint(sims: List<AvailableSim>): String {
        if (sims.isEmpty()) return EMPTY
        return sims
            .sortedWith(compareBy({ it.slot }, { it.subscriptionId }))
            .joinToString("|") { sim ->
                buildString {
                    append(sim.slot)
                    append(':')
                    append(sim.subscriptionId)
                    val icc = sim.iccId?.trim().orEmpty()
                    if (icc.isNotEmpty()) {
                        append(':')
                        append(icc)
                    }
                }
            }
    }

    fun hasChanged(previous: String?, current: List<AvailableSim>): Boolean {
        val prior = parse(previous) ?: return false
        if (prior.size != current.size) return true
        if (prior.isEmpty()) return current.isNotEmpty()

        val currentBySlot = current.associateBy { it.slot }
        if (prior.map { it.slot }.toSet() != currentBySlot.keys) return true

        return prior.any { prev ->
            val curr = currentBySlot.getValue(prev.slot)
            if (prev.subscriptionId != curr.subscriptionId) return@any true
            val prevIcc = prev.iccId?.trim().orEmpty()
            val currIcc = curr.iccId?.trim().orEmpty()
            prevIcc.isNotEmpty() && currIcc.isNotEmpty() && prevIcc != currIcc
        }
    }

    fun parse(fingerprint: String?): List<Identity>? {
        if (fingerprint.isNullOrBlank() || fingerprint.equals("false", ignoreCase = true)) {
            return null
        }
        if (fingerprint == EMPTY) return emptyList()
        return fingerprint.split("|").map { part ->
            val bits = part.split(":", limit = 3)
            if (bits.size < 2) return null
            val slot = bits[0].toIntOrNull() ?: return null
            val subscriptionId = bits[1].toIntOrNull() ?: return null
            val iccId = bits.getOrNull(2)?.trim()?.takeIf { it.isNotEmpty() }
            Identity(slot, subscriptionId, iccId)
        }
    }
}
