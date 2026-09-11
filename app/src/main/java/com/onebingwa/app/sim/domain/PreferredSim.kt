package com.onebingwa.app.sim.domain

enum class PreferredSimTrigger {
    GROUP_JOIN,
    CONFIG_CHECK,
}

data class PreferredSimPrompt(
    val sims: List<AvailableSim>,
    val selectedSlot: Int,
)

sealed class PreferredSimDecision {
    data object Hidden : PreferredSimDecision()
    data class AutoSelected(val sim: AvailableSim) : PreferredSimDecision()
    data class NeedsChoice(val prompt: PreferredSimPrompt) : PreferredSimDecision()
}
