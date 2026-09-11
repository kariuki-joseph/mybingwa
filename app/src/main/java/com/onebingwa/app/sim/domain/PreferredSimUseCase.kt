package com.onebingwa.app.sim.domain

import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import javax.inject.Inject

class PreferredSimUseCase @Inject constructor(
    private val simCardService: SimCardService,
    private val settingsRepository: SettingsRepository,
) {
    suspend fun evaluate(
        trigger: PreferredSimTrigger,
        hasJoinedGroup: Boolean = false,
    ): PreferredSimDecision {
        if (!simCardService.canReadSubscriptions()) {
            return PreferredSimDecision.Hidden
        }

        val sims = simCardService.getAvailableSims()
        val fingerprint = SimConfiguration.fingerprint(sims)

        if (sims.isEmpty()) {
            return PreferredSimDecision.Hidden
        }

        if (sims.size == 1) {
            persistPreferredSlot(sims.first().slot)
            persistFingerprint(fingerprint)
            return PreferredSimDecision.AutoSelected(sims.first())
        }

        if (trigger == PreferredSimTrigger.GROUP_JOIN) {
            return PreferredSimDecision.NeedsChoice(
                PreferredSimPrompt(sims = sims, selectedSlot = selectedSlot(sims)),
            )
        }

        val lastConfirmed = lastConfirmedFingerprint()
        val configChanged = SimConfiguration.hasChanged(lastConfirmed, sims)
        if (!configChanged && lastConfirmed != null && lastConfirmed != fingerprint) {
            persistFingerprint(fingerprint)
        }
        val joinedButNeverConfirmed = lastConfirmed == null && hasJoinedGroup
        return if (configChanged || joinedButNeverConfirmed) {
            PreferredSimDecision.NeedsChoice(
                PreferredSimPrompt(sims = sims, selectedSlot = selectedSlot(sims)),
            )
        } else {
            PreferredSimDecision.Hidden
        }
    }

    suspend fun confirm(slot: Int) {
        val sims = simCardService.getAvailableSims()
        if (sims.none { it.slot == slot }) return
        persistPreferredSlot(slot)
        persistFingerprint(SimConfiguration.fingerprint(sims))
    }

    private suspend fun selectedSlot(sims: List<AvailableSim>): Int {
        val preferred = preferredSlotFromSettings()
        return if (sims.any { it.slot == preferred }) preferred else sims.first().slot
    }

    private suspend fun preferredSlotFromSettings(): Int {
        val useSim2 = settingsRepository.getSetting(AppSetting.DIAL_USSD_VIA_SIM_2).toBoolean()
        return if (useSim2) 2 else 1
    }

    private suspend fun lastConfirmedFingerprint(): String? {
        val raw = settingsRepository.getSetting(AppSetting.CONFIRMED_USSD_SIM_CONFIG)
        if (raw.isBlank() || raw.equals("false", ignoreCase = true) || raw == SimConfiguration.EMPTY) {
            return null
        }
        return raw
    }

    private suspend fun persistPreferredSlot(slot: Int) {
        if (slot == 2) {
            settingsRepository.saveSetting(AppSetting.DIAL_USSD_VIA_SIM_2, true.toString())
            settingsRepository.saveSetting(AppSetting.DIAL_USSD_VIA_SIM_1, false.toString())
        } else {
            settingsRepository.saveSetting(AppSetting.DIAL_USSD_VIA_SIM_1, true.toString())
            settingsRepository.saveSetting(AppSetting.DIAL_USSD_VIA_SIM_2, false.toString())
        }
    }

    private suspend fun persistFingerprint(fingerprint: String) {
        settingsRepository.saveSetting(AppSetting.CONFIRMED_USSD_SIM_CONFIG, fingerprint)
    }
}
