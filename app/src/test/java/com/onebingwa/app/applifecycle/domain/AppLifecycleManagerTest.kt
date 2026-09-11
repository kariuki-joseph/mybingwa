package com.onebingwa.app.applifecycle.domain

import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.applifecycle.domain.usecase.ValidateStartupUseCase
import com.onebingwa.app.testutil.fakes.FakeDeviceSettingsRepository
import com.onebingwa.app.testutil.fakes.FakeSettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppLifecycleManagerTest {

    @Test
    fun `restored running starts runtime services`() = runTest {
        val settings = FakeSettingsRepository()
        val live = DefaultAppControl(settings, validateStartup())
        live.restorePersistedState()
        live.startApp()

        val restarted = DefaultAppControl(settings, validateStartup())
        val runtime = RecordingAppRuntimeServices()
        val manager = AppLifecycleManager(
            appControl = restarted,
            runtimeServices = runtime,
            applicationScope = CoroutineScope(UnconfinedTestDispatcher(testScheduler)),
        )

        manager.start()
        advanceUntilIdle()

        assertEquals(AppState.STATE_RUNNING, restarted.appState.value)
        assertEquals(1, runtime.startCount)
        assertEquals(0, runtime.stopCount)
    }

    @Test
    fun `restored stopped does not start runtime services`() = runTest {
        val settings = FakeSettingsRepository()
        val live = DefaultAppControl(settings, validateStartup())
        live.restorePersistedState()
        live.startApp()
        live.stopApp()

        val restarted = DefaultAppControl(settings, validateStartup())
        val runtime = RecordingAppRuntimeServices()
        val manager = AppLifecycleManager(
            appControl = restarted,
            runtimeServices = runtime,
            applicationScope = CoroutineScope(UnconfinedTestDispatcher(testScheduler)),
        )

        manager.start()
        advanceUntilIdle()

        assertEquals(AppState.STATE_STOPPED, restarted.appState.value)
        assertEquals(0, runtime.startCount)
        assertEquals(1, runtime.stopCount)
        assertTrue(runtime.stopCalls.single().wipeWork.not())
    }

    @Test
    fun `explicit stop after restore wipes queued work`() = runTest {
        val settings = FakeSettingsRepository()
        val control = DefaultAppControl(settings, validateStartup())
        control.restorePersistedState()
        control.startApp()
        val runtime = RecordingAppRuntimeServices()
        val manager = AppLifecycleManager(
            appControl = control,
            runtimeServices = runtime,
            applicationScope = CoroutineScope(UnconfinedTestDispatcher(testScheduler)),
        )

        manager.start()
        advanceUntilIdle()
        control.stopApp()
        advanceUntilIdle()

        assertEquals(1, runtime.startCount)
        assertEquals(1, runtime.stopCount)
        assertTrue(runtime.stopCalls.single().wipeWork)
    }

    @Test
    fun `restored paused pauses runtime services`() = runTest {
        val settings = FakeSettingsRepository()
        val live = DefaultAppControl(settings, validateStartup())
        live.restorePersistedState()
        live.startApp()
        live.pauseApp()

        val restarted = DefaultAppControl(settings, validateStartup())
        val runtime = RecordingAppRuntimeServices()
        val manager = AppLifecycleManager(
            appControl = restarted,
            runtimeServices = runtime,
            applicationScope = CoroutineScope(UnconfinedTestDispatcher(testScheduler)),
        )

        manager.start()
        advanceUntilIdle()

        assertEquals(AppState.STATE_PAUSED, restarted.appState.value)
        assertEquals(0, runtime.startCount)
        assertEquals(1, runtime.pauseCount)
        assertEquals(0, runtime.stopCount)
    }

    @Test
    fun `start is idempotent`() = runTest {
        val settings = FakeSettingsRepository()
        settings.set(AppSetting.APP_STATE, AppState.STATE_RUNNING.name)
        val control = DefaultAppControl(settings, validateStartup())
        val runtime = RecordingAppRuntimeServices()
        val manager = AppLifecycleManager(
            appControl = control,
            runtimeServices = runtime,
            applicationScope = CoroutineScope(UnconfinedTestDispatcher(testScheduler)),
        )

        manager.start()
        manager.start()
        advanceUntilIdle()

        assertEquals(1, runtime.startCount)
    }

    @Test
    fun `start while locked does not restore or apply runtime`() = runTest {
        val settings = FakeSettingsRepository()
        settings.set(AppSetting.APP_STATE, AppState.STATE_RUNNING.name)
        val control = DefaultAppControl(settings, validateStartup())
        val runtime = RecordingAppRuntimeServices()
        val unlocked = mutableUserUnlock(false)
        val manager = AppLifecycleManager(
            appControl = control,
            runtimeServices = runtime,
            applicationScope = CoroutineScope(UnconfinedTestDispatcher(testScheduler)),
            userUnlockChecker = unlocked,
        )

        manager.start()
        advanceUntilIdle()

        assertEquals(AppState.STATE_STOPPED, control.appState.value)
        assertEquals(0, runtime.startCount)
        assertEquals(0, runtime.pauseCount)
        assertEquals(0, runtime.stopCount)
    }

    @Test
    fun `start after unlock restores persisted running`() = runTest {
        val settings = FakeSettingsRepository()
        settings.set(AppSetting.APP_STATE, AppState.STATE_RUNNING.name)
        val control = DefaultAppControl(settings, validateStartup())
        val runtime = RecordingAppRuntimeServices()
        val unlocked = mutableUserUnlock(false)
        val manager = AppLifecycleManager(
            appControl = control,
            runtimeServices = runtime,
            applicationScope = CoroutineScope(UnconfinedTestDispatcher(testScheduler)),
            userUnlockChecker = unlocked,
        )

        manager.start()
        advanceUntilIdle()
        unlocked.value = true
        manager.start()
        advanceUntilIdle()

        assertEquals(AppState.STATE_RUNNING, control.appState.value)
        assertEquals(1, runtime.startCount)
    }

    private fun validateStartup() = ValidateStartupUseCase(FakeDeviceSettingsRepository())

    private fun mutableUserUnlock(initial: Boolean) = object : UserUnlockChecker {
        var value = initial
        override fun isUserUnlocked(): Boolean = value
    }

    private class RecordingAppRuntimeServices : AppRuntimeServices {
        var startCount = 0
        var pauseCount = 0
        var stopCount = 0
        val stopCalls = mutableListOf<StopCall>()

        override suspend fun startRuntime() {
            startCount += 1
        }

        override suspend fun pauseRuntime() {
            pauseCount += 1
        }

        override suspend fun stopRuntime(wipeWork: Boolean) {
            stopCount += 1
            stopCalls += StopCall(wipeWork)
        }

        data class StopCall(val wipeWork: Boolean)
    }
}
