package com.onebingwa.app.applifecycle.domain

import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.applifecycle.domain.usecase.ValidateStartupUseCase
import com.onebingwa.app.testutil.fakes.FakeSettingsRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultAppControlTest {

    @Test
    fun `startApp persists running and a new instance restores running after process death`() =
        runTest {
            val settings = FakeSettingsRepository()
            val live = DefaultAppControl(settings, validateStartup())
            live.restorePersistedState()

            live.startApp()

            assertEquals(AppState.STATE_RUNNING, live.appState.value)
            assertEquals(AppState.STATE_RUNNING.name, settings.getSetting(AppSetting.APP_STATE))

            val restarted = DefaultAppControl(settings, validateStartup())
            assertEquals(AppState.STATE_STOPPED, restarted.appState.value)

            restarted.restorePersistedState()

            assertEquals(AppState.STATE_RUNNING, restarted.appState.value)
            assertEquals(AppState.STATE_RUNNING.name, settings.getSetting(AppSetting.APP_STATE))
        }

    @Test
    fun `stopApp persists stopped and a new instance stays stopped after process death`() =
        runTest {
            val settings = FakeSettingsRepository()
            val live = DefaultAppControl(settings, validateStartup())
            live.restorePersistedState()
            live.startApp()
            live.stopApp()

            assertEquals(AppState.STATE_STOPPED, live.appState.value)
            assertEquals(AppState.STATE_STOPPED.name, settings.getSetting(AppSetting.APP_STATE))

            val restarted = DefaultAppControl(settings, validateStartup())
            restarted.restorePersistedState()

            assertEquals(AppState.STATE_STOPPED, restarted.appState.value)
            assertEquals(AppState.STATE_STOPPED.name, settings.getSetting(AppSetting.APP_STATE))
        }

    @Test
    fun `pauseApp persists paused and is restored after process death`() = runTest {
        val settings = FakeSettingsRepository()
        val live = DefaultAppControl(settings, validateStartup())
        live.restorePersistedState()
        live.startApp()
        live.pauseApp()

        val restarted = DefaultAppControl(settings, validateStartup())
        restarted.restorePersistedState()

        assertEquals(AppState.STATE_PAUSED, restarted.appState.value)
    }

    @Test
    fun `restore of unknown value stays stopped without overwriting disk`() = runTest {
        val settings = FakeSettingsRepository()
        settings.set(AppSetting.APP_STATE, "not-a-state")

        val control = DefaultAppControl(settings, validateStartup())
        control.restorePersistedState()

        assertEquals(AppState.STATE_STOPPED, control.appState.value)
        assertEquals("not-a-state", settings.getSetting(AppSetting.APP_STATE))
    }

    @Test
    fun `restore read failure does not write stopped over disk`() = runTest {
        val inner = FakeSettingsRepository()
        inner.set(AppSetting.APP_STATE, AppState.STATE_RUNNING.name)
        val settings = RestoreFailSettingsRepository(inner)

        val control = DefaultAppControl(settings, validateStartup())
        control.restorePersistedState()

        assertEquals(AppState.STATE_STOPPED, control.appState.value)
        assertEquals(0, settings.saveCount)
        assertEquals(AppState.STATE_RUNNING.name, inner.getSetting(AppSetting.APP_STATE))
    }

    @Test
    fun `stopApp before restore waits and cannot clobber disk RUNNING`() = runTest {
        val settings = FakeSettingsRepository()
        settings.set(AppSetting.APP_STATE, AppState.STATE_RUNNING.name)
        val control = DefaultAppControl(settings, validateStartup())

        val stopJob = launch { control.stopApp() }
        yield()

        assertTrue(stopJob.isActive)
        assertEquals(AppState.STATE_RUNNING.name, settings.getSetting(AppSetting.APP_STATE))
        assertEquals(AppState.STATE_STOPPED, control.appState.value)

        control.restorePersistedState()
        stopJob.join()

        assertEquals(AppState.STATE_STOPPED, control.appState.value)
        assertEquals(AppState.STATE_STOPPED.name, settings.getSetting(AppSetting.APP_STATE))
    }

    @Test
    fun `pauseIfRunning after restore sees RUNNING`() = runTest {
        val settings = FakeSettingsRepository()
        settings.set(AppSetting.APP_STATE, AppState.STATE_RUNNING.name)
        val control = DefaultAppControl(settings, validateStartup())

        assertEquals(AppState.STATE_STOPPED, control.appState.value)
        control.restorePersistedState()
        assertEquals(AppState.STATE_RUNNING, control.appState.value)

        if (control.appState.value == AppState.STATE_RUNNING) {
            control.pauseApp()
        }

        assertEquals(AppState.STATE_PAUSED, control.appState.value)
        assertEquals(AppState.STATE_PAUSED.name, settings.getSetting(AppSetting.APP_STATE))
    }

    @Test
    fun `parsePersistedState accepts enum names and ignores junk`() {
        assertEquals(AppState.STATE_RUNNING, DefaultAppControl.parsePersistedState("STATE_RUNNING"))
        assertEquals(AppState.STATE_PAUSED, DefaultAppControl.parsePersistedState("state_paused"))
        assertNull(DefaultAppControl.parsePersistedState(""))
        assertNull(DefaultAppControl.parsePersistedState("false"))
    }

    private fun validateStartup() = ValidateStartupUseCase(FakeSettingsRepository())

    private class RestoreFailSettingsRepository(
        private val inner: FakeSettingsRepository,
    ) : SettingsRepository by inner {
        var saveCount = 0

        override suspend fun getSetting(setting: AppSetting): String {
            if (setting == AppSetting.APP_STATE) {
                error("room failed")
            }
            return inner.getSetting(setting)
        }

        override suspend fun saveSetting(setting: AppSetting, value: String) {
            saveCount += 1
            inner.saveSetting(setting, value)
        }
    }
}
