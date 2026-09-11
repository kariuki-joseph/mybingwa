package com.onebingwa.app.sim.domain

import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.testutil.fakes.FakeSettingsRepository
import com.onebingwa.app.testutil.fakes.FakeSimCardService
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PreferredSimUseCaseTest {

    private val sim1 = AvailableSim(slot = 1, subscriptionId = 11, displayName = "SIM 1")
    private val sim2 = AvailableSim(slot = 2, subscriptionId = 22, displayName = "Work")

    @Test
    fun `one SIM auto-selects and skips the picker on join`() = runTest {
        val settings = FakeSettingsRepository()
        val sims = FakeSimCardService(listOf(sim2))
        val useCase = PreferredSimUseCase(sims, settings)

        val decision = useCase.evaluate(PreferredSimTrigger.GROUP_JOIN)

        assertTrue(decision is PreferredSimDecision.AutoSelected)
        assertEquals(2, (decision as PreferredSimDecision.AutoSelected).sim.slot)
        assertEquals("true", settings.getSetting(AppSetting.DIAL_USSD_VIA_SIM_2))
        assertEquals("false", settings.getSetting(AppSetting.DIAL_USSD_VIA_SIM_1))
        assertEquals("2:22", settings.getSetting(AppSetting.CONFIRMED_USSD_SIM_CONFIG))
    }

    @Test
    fun `one SIM auto-selects on config check`() = runTest {
        val settings = FakeSettingsRepository()
        val useCase = PreferredSimUseCase(FakeSimCardService(listOf(sim1)), settings)

        val decision = useCase.evaluate(PreferredSimTrigger.CONFIG_CHECK, hasJoinedGroup = true)

        assertTrue(decision is PreferredSimDecision.AutoSelected)
        assertEquals(1, (decision as PreferredSimDecision.AutoSelected).sim.slot)
    }

    @Test
    fun `one SIM after swap auto persists the new subscription without prompting`() = runTest {
        val settings = FakeSettingsRepository()
        val sims = FakeSimCardService(
            listOf(AvailableSim(slot = 1, subscriptionId = 11, displayName = "Old", iccId = "icc-old")),
        )
        val useCase = PreferredSimUseCase(sims, settings)
        useCase.evaluate(PreferredSimTrigger.CONFIG_CHECK, hasJoinedGroup = true)

        val replacement = AvailableSim(
            slot = 1,
            subscriptionId = 99,
            displayName = "New",
            iccId = "icc-new",
        )
        sims.sims = listOf(replacement)

        val decision = useCase.evaluate(PreferredSimTrigger.CONFIG_CHECK, hasJoinedGroup = true)

        assertTrue(decision is PreferredSimDecision.AutoSelected)
        assertEquals(99, (decision as PreferredSimDecision.AutoSelected).sim.subscriptionId)
        assertEquals("true", settings.getSetting(AppSetting.DIAL_USSD_VIA_SIM_1))
        assertEquals("false", settings.getSetting(AppSetting.DIAL_USSD_VIA_SIM_2))
        assertEquals("1:99:icc-new", settings.getSetting(AppSetting.CONFIRMED_USSD_SIM_CONFIG))
    }

    @Test
    fun `one SIM moved to the other slot auto persists without prompting`() = runTest {
        val settings = FakeSettingsRepository()
        val sims = FakeSimCardService(listOf(sim1.copy(iccId = "icc-a")))
        val useCase = PreferredSimUseCase(sims, settings)
        useCase.evaluate(PreferredSimTrigger.CONFIG_CHECK, hasJoinedGroup = true)

        sims.sims = listOf(
            AvailableSim(slot = 2, subscriptionId = 11, displayName = "SIM 1", iccId = "icc-a"),
        )

        val decision = useCase.evaluate(PreferredSimTrigger.CONFIG_CHECK, hasJoinedGroup = true)

        assertTrue(decision is PreferredSimDecision.AutoSelected)
        assertEquals(2, (decision as PreferredSimDecision.AutoSelected).sim.slot)
        assertEquals("true", settings.getSetting(AppSetting.DIAL_USSD_VIA_SIM_2))
        assertEquals("2:11:icc-a", settings.getSetting(AppSetting.CONFIRMED_USSD_SIM_CONFIG))
    }

    @Test
    fun `dual-SIM phone with only one SIM inserted auto-adapts after replacement`() = runTest {
        val settings = FakeSettingsRepository()
        val sims = FakeSimCardService(listOf(sim1, sim2))
        val useCase = PreferredSimUseCase(sims, settings)
        useCase.confirm(1)

        val onlyRemaining = AvailableSim(slot = 2, subscriptionId = 77, displayName = "Only")
        sims.sims = listOf(onlyRemaining)

        val decision = useCase.evaluate(PreferredSimTrigger.CONFIG_CHECK, hasJoinedGroup = true)

        assertTrue(decision is PreferredSimDecision.AutoSelected)
        assertEquals(2, (decision as PreferredSimDecision.AutoSelected).sim.slot)
        assertEquals("true", settings.getSetting(AppSetting.DIAL_USSD_VIA_SIM_2))
        assertEquals("2:77", settings.getSetting(AppSetting.CONFIRMED_USSD_SIM_CONFIG))
    }

    @Test
    fun `zero SIMs hide the picker`() = runTest {
        val useCase = PreferredSimUseCase(FakeSimCardService(), FakeSettingsRepository())

        val decision = useCase.evaluate(PreferredSimTrigger.GROUP_JOIN)

        assertEquals(PreferredSimDecision.Hidden, decision)
    }

    @Test
    fun `unread subscriptions do not clobber a confirmed fingerprint`() = runTest {
        val settings = FakeSettingsRepository()
        val sims = FakeSimCardService(listOf(sim1, sim2))
        val useCase = PreferredSimUseCase(sims, settings)
        useCase.confirm(1)
        val confirmed = settings.getSetting(AppSetting.CONFIRMED_USSD_SIM_CONFIG)

        sims.canRead = false
        assertEquals(
            PreferredSimDecision.Hidden,
            useCase.evaluate(PreferredSimTrigger.CONFIG_CHECK, hasJoinedGroup = true),
        )
        assertEquals(confirmed, settings.getSetting(AppSetting.CONFIRMED_USSD_SIM_CONFIG))
        assertEquals("false", settings.getSetting(AppSetting.DIAL_USSD_VIA_SIM_2))
    }

    @Test
    fun `group join with two SIMs always asks even if config is unchanged`() = runTest {
        val settings = FakeSettingsRepository()
        val sims = FakeSimCardService(listOf(sim1, sim2))
        val useCase = PreferredSimUseCase(sims, settings)
        useCase.confirm(1)

        val decision = useCase.evaluate(PreferredSimTrigger.GROUP_JOIN)

        val prompt = (decision as PreferredSimDecision.NeedsChoice).prompt
        assertEquals(listOf(1, 2), prompt.sims.map { it.slot })
        assertEquals(1, prompt.selectedSlot)
    }

    @Test
    fun `two SIMs after fingerprint change prompt`() = runTest {
        val settings = FakeSettingsRepository()
        val sims = FakeSimCardService(listOf(sim1, sim2))
        val useCase = PreferredSimUseCase(sims, settings)
        useCase.confirm(2)

        sims.sims = listOf(
            sim1,
            sim2.copy(subscriptionId = 99, iccId = "8901"),
        )

        val decision = useCase.evaluate(PreferredSimTrigger.CONFIG_CHECK)
        assertTrue(decision is PreferredSimDecision.NeedsChoice)
        assertEquals(2, (decision as PreferredSimDecision.NeedsChoice).prompt.selectedSlot)
    }

    @Test
    fun `two SIMs same fingerprint do not prompt`() = runTest {
        val settings = FakeSettingsRepository()
        val sims = FakeSimCardService(listOf(sim1, sim2))
        val useCase = PreferredSimUseCase(sims, settings)
        useCase.confirm(2)

        val decision = useCase.evaluate(PreferredSimTrigger.CONFIG_CHECK, hasJoinedGroup = true)

        assertEquals(PreferredSimDecision.Hidden, decision)
        assertEquals("1:11|2:22", settings.getSetting(AppSetting.CONFIRMED_USSD_SIM_CONFIG))
    }

    @Test
    fun `swapping slots is a configuration change`() = runTest {
        val settings = FakeSettingsRepository()
        val sims = FakeSimCardService(listOf(sim1, sim2))
        val useCase = PreferredSimUseCase(sims, settings)
        useCase.confirm(1)

        sims.sims = listOf(
            AvailableSim(slot = 1, subscriptionId = 22, displayName = "Work"),
            AvailableSim(slot = 2, subscriptionId = 11, displayName = "SIM 1"),
        )

        assertTrue(
            useCase.evaluate(PreferredSimTrigger.CONFIG_CHECK) is PreferredSimDecision.NeedsChoice,
        )
    }

    @Test
    fun `ICCID change without slot change prompts on dual SIM`() = runTest {
        val settings = FakeSettingsRepository()
        val sims = FakeSimCardService(
            listOf(sim1.copy(iccId = "icc-a"), sim2.copy(iccId = "icc-b")),
        )
        val useCase = PreferredSimUseCase(sims, settings)
        useCase.confirm(1)

        sims.sims = listOf(sim1.copy(iccId = "icc-replaced"), sim2.copy(iccId = "icc-b"))

        assertTrue(
            useCase.evaluate(PreferredSimTrigger.CONFIG_CHECK, hasJoinedGroup = true)
                is PreferredSimDecision.NeedsChoice,
        )
    }

    @Test
    fun `ICCID appearing later does not prompt and upgrades the stored fingerprint`() = runTest {
        val settings = FakeSettingsRepository()
        val sims = FakeSimCardService(listOf(sim1, sim2))
        val useCase = PreferredSimUseCase(sims, settings)
        useCase.confirm(1)

        sims.sims = listOf(sim1.copy(iccId = "icc-a"), sim2.copy(iccId = "icc-b"))

        assertEquals(
            PreferredSimDecision.Hidden,
            useCase.evaluate(PreferredSimTrigger.CONFIG_CHECK, hasJoinedGroup = true),
        )
        assertEquals(
            "1:11:icc-a|2:22:icc-b",
            settings.getSetting(AppSetting.CONFIRMED_USSD_SIM_CONFIG),
        )
    }

    @Test
    fun `unconfirmed dual SIM does not prompt until the device has joined`() = runTest {
        val useCase = PreferredSimUseCase(
            FakeSimCardService(listOf(sim1, sim2)),
            FakeSettingsRepository(),
        )

        assertEquals(
            PreferredSimDecision.Hidden,
            useCase.evaluate(PreferredSimTrigger.CONFIG_CHECK, hasJoinedGroup = false),
        )
        assertTrue(
            useCase.evaluate(PreferredSimTrigger.CONFIG_CHECK, hasJoinedGroup = true)
                is PreferredSimDecision.NeedsChoice,
        )
    }

    @Test
    fun `adding a second SIM after a one-SIM confirm prompts on home`() = runTest {
        val settings = FakeSettingsRepository()
        val sims = FakeSimCardService(listOf(sim1))
        val useCase = PreferredSimUseCase(sims, settings)
        useCase.evaluate(PreferredSimTrigger.GROUP_JOIN)

        sims.sims = listOf(sim1, sim2)

        assertTrue(
            useCase.evaluate(PreferredSimTrigger.CONFIG_CHECK, hasJoinedGroup = true)
                is PreferredSimDecision.NeedsChoice,
        )
    }

    @Test
    fun `confirm persists the chosen slot and fingerprint`() = runTest {
        val settings = FakeSettingsRepository()
        val useCase = PreferredSimUseCase(FakeSimCardService(listOf(sim1, sim2)), settings)

        useCase.confirm(2)

        assertEquals("true", settings.getSetting(AppSetting.DIAL_USSD_VIA_SIM_2))
        assertEquals("false", settings.getSetting(AppSetting.DIAL_USSD_VIA_SIM_1))
        assertEquals("1:11|2:22", settings.getSetting(AppSetting.CONFIRMED_USSD_SIM_CONFIG))
        assertNull(
            (useCase.evaluate(PreferredSimTrigger.CONFIG_CHECK) as? PreferredSimDecision.NeedsChoice),
        )
    }
}

class SimConfigurationTest {

    @Test
    fun `fingerprint includes slot subscription and icc when present`() {
        val sims = listOf(
            AvailableSim(slot = 2, subscriptionId = 22, displayName = "B", iccId = "icc-b"),
            AvailableSim(slot = 1, subscriptionId = 11, displayName = "A", iccId = "icc-a"),
        )

        assertEquals("1:11:icc-a|2:22:icc-b", SimConfiguration.fingerprint(sims))
    }

    @Test
    fun `empty SIM list uses a confirmed-empty sentinel`() {
        assertEquals(SimConfiguration.EMPTY, SimConfiguration.fingerprint(emptyList()))
    }

    @Test
    fun `hasChanged is false when ICCID is newly revealed`() {
        val current = listOf(
            AvailableSim(slot = 1, subscriptionId = 11, displayName = "A", iccId = "icc-a"),
            AvailableSim(slot = 2, subscriptionId = 22, displayName = "B", iccId = "icc-b"),
        )

        assertFalse(SimConfiguration.hasChanged("1:11|2:22", current))
    }

    @Test
    fun `hasChanged is true when ICCID is replaced on the same slot`() {
        val current = listOf(
            AvailableSim(slot = 1, subscriptionId = 11, displayName = "A", iccId = "icc-new"),
            AvailableSim(slot = 2, subscriptionId = 22, displayName = "B", iccId = "icc-b"),
        )

        assertTrue(SimConfiguration.hasChanged("1:11:icc-a|2:22:icc-b", current))
    }

    @Test
    fun `hasChanged is true when SIMs move to the other slots`() {
        val current = listOf(
            AvailableSim(slot = 1, subscriptionId = 22, displayName = "B"),
            AvailableSim(slot = 2, subscriptionId = 11, displayName = "A"),
        )

        assertTrue(SimConfiguration.hasChanged("1:11|2:22", current))
    }
}
