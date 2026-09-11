package com.onebingwa.app.sim.domain

data class AvailableSim(
    val slot: Int,
    val subscriptionId: Int,
    val displayName: String,
    val carrierName: String? = null,
    val iccId: String? = null,
) {
    val slotLabel: String get() = "SIM $slot"

    val subtitle: String?
        get() = slotLabel.takeUnless { displayName.equals(it, ignoreCase = true) }
}
