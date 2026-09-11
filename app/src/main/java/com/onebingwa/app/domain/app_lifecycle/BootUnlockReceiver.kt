package com.onebingwa.app.domain.app_lifecycle

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.EntryPointAccessors

/**
 * Wakes the process after reboot. Restore of persisted APP_STATE (Room / CE storage)
 * happens only after credential unlock via [AppLifecycleManager.start].
 */
class BootUnlockReceiver @JvmOverloads constructor(
    private val isUserUnlocked: (Context) -> Boolean = UserUnlockChecker::isCredentialUnlocked,
    private val startLifecycle: (Context) -> Unit = Companion::startLifecycleFromHilt,
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action !in HANDLED_ACTIONS) return
        if (!isUserUnlocked(context)) return
        startLifecycle(context)
    }

    companion object {
        val HANDLED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_USER_UNLOCKED,
        )

        private fun startLifecycleFromHilt(context: Context) {
            EntryPointAccessors.fromApplication(
                context.applicationContext,
                BootUnlockEntryPoint::class.java,
            ).appLifecycleManager().start()
        }
    }
}
