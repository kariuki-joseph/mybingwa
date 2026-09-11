package com.onebingwa.app.domain.app_lifecycle

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29], manifest = Config.NONE)
class BootUnlockReceiverTest {

    @Test
    fun `BOOT_COMPLETED while unlocked starts lifecycle`() {
        val probe = Probe()
        val receiver = BootUnlockReceiver(
            isUserUnlocked = { true },
            startLifecycle = probe::start,
        )

        receiver.onReceive(context(), Intent(Intent.ACTION_BOOT_COMPLETED))

        assertEquals(1, probe.startCount)
    }

    @Test
    fun `BOOT_COMPLETED while locked does not start lifecycle`() {
        val probe = Probe()
        val receiver = BootUnlockReceiver(
            isUserUnlocked = { false },
            startLifecycle = probe::start,
        )

        receiver.onReceive(context(), Intent(Intent.ACTION_BOOT_COMPLETED))

        assertEquals(0, probe.startCount)
    }

    @Test
    fun `USER_UNLOCKED while unlocked starts lifecycle`() {
        val probe = Probe()
        val receiver = BootUnlockReceiver(
            isUserUnlocked = { true },
            startLifecycle = probe::start,
        )

        receiver.onReceive(context(), Intent(Intent.ACTION_USER_UNLOCKED))

        assertEquals(1, probe.startCount)
    }

    @Test
    fun `USER_UNLOCKED while locked does not start lifecycle`() {
        val probe = Probe()
        val receiver = BootUnlockReceiver(
            isUserUnlocked = { false },
            startLifecycle = probe::start,
        )

        receiver.onReceive(context(), Intent(Intent.ACTION_USER_UNLOCKED))

        assertEquals(0, probe.startCount)
    }

    @Test
    fun `LOCKED_BOOT_COMPLETED never starts lifecycle`() {
        val probe = Probe()
        val receiver = BootUnlockReceiver(
            isUserUnlocked = { true },
            startLifecycle = probe::start,
        )

        receiver.onReceive(context(), Intent(Intent.ACTION_LOCKED_BOOT_COMPLETED))

        assertEquals(0, probe.startCount)
    }

    @Test
    fun `unknown action is ignored`() {
        val probe = Probe()
        val receiver = BootUnlockReceiver(
            isUserUnlocked = { true },
            startLifecycle = probe::start,
        )

        receiver.onReceive(context(), Intent(Intent.ACTION_SCREEN_ON))

        assertEquals(0, probe.startCount)
    }

    @Test
    fun `handled actions do not include locked boot`() {
        assertTrue(Intent.ACTION_BOOT_COMPLETED in BootUnlockReceiver.HANDLED_ACTIONS)
        assertTrue(Intent.ACTION_USER_UNLOCKED in BootUnlockReceiver.HANDLED_ACTIONS)
        assertFalse(Intent.ACTION_LOCKED_BOOT_COMPLETED in BootUnlockReceiver.HANDLED_ACTIONS)
    }

    @Test
    fun `null intent is ignored`() {
        val probe = Probe()
        val receiver = BootUnlockReceiver(
            isUserUnlocked = { true },
            startLifecycle = probe::start,
        )

        receiver.onReceive(context(), null)

        assertEquals(0, probe.startCount)
    }

    private fun context(): Context = ApplicationProvider.getApplicationContext()

    private class Probe {
        var startCount = 0

        fun start(@Suppress("UNUSED_PARAMETER") context: Context) {
            startCount += 1
        }
    }
}
