package com.onebingwa.app.sim.domain

object SimDisplayNameResolver {

    fun resolve(slot: Int, displayName: String?, carrierName: String?): String {
        val customName = displayName?.trim().orEmpty()
        if (customName.isNotEmpty()) return customName

        val carrier = carrierName?.trim().orEmpty()
        if (carrier.isNotEmpty()) return carrier

        return "SIM $slot"
    }
}
