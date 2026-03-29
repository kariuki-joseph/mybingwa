package com.example.bingwahybrid.infrastructure.contacts

import android.Manifest
import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import com.example.bingwahybrid.data.local.dao.PrefsDao
import com.example.bingwahybrid.domain.contacts.PhonebookSyncMode
import com.example.bingwahybrid.domain.contacts.usecase.SyncPhonebookContactsUseCase
import com.example.bingwahybrid.domain.enums.AppSetting
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

private const val DEBOUNCE_MS = 2_500L

/**
 * When auto-save contacts is on and READ_CONTACTS is granted (same flow as auto-save permission),
 * registers a debounced [ContentObserver] for phonebook → app import.
 */
@Singleton
class PhonebookContactsSyncCoordinator @Inject constructor(
    @ApplicationContext private val context: Context,
    private val prefsDao: PrefsDao,
    private val syncPhonebookContactsUseCase: SyncPhonebookContactsUseCase,
    private val applicationScope: CoroutineScope,
) {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val autoSaveContactsEnabled = AtomicBoolean(false)
    private var observerRegistered = false
    private val runMutex = Mutex()

    private val observer = object : ContentObserver(mainHandler) {
        override fun onChange(selfChange: Boolean) {
            mainHandler.removeCallbacks(debounceRunnable)
            mainHandler.postDelayed(debounceRunnable, DEBOUNCE_MS)
        }
    }

    private val debounceRunnable = Runnable {
        applicationScope.launch(Dispatchers.IO) {
            runMutex.withLock {
                if (!autoSaveContactsEnabled.get() || !hasReadContactsPermission()) return@withLock
                syncPhonebookContactsUseCase(PhonebookSyncMode.Delta)
            }
        }
    }

    fun start() {
        applicationScope.launch(Dispatchers.IO) {
            val initial = prefsDao.getSetting(AppSetting.AUTO_SAVE_CONTACTS.name)
            autoSaveContactsEnabled.set(initial?.value == "true")
            mainHandler.post { updateObserverRegistration() }

            prefsDao.observeSetting(AppSetting.AUTO_SAVE_CONTACTS.name).collect { pref ->
                autoSaveContactsEnabled.set(pref?.value == "true")
                mainHandler.post { updateObserverRegistration() }
            }
        }
    }

    /** Call after READ_CONTACTS is granted (e.g. auto-save permission flow) so the observer can register immediately. */
    fun refreshRegistration() {
        mainHandler.post { updateObserverRegistration() }
    }

    private fun updateObserverRegistration() {
        val want = autoSaveContactsEnabled.get() && hasReadContactsPermission()
        if (want && !observerRegistered) {
            appContext.contentResolver.registerContentObserver(
                ContactsContract.Contacts.CONTENT_URI,
                true,
                observer,
            )
            observerRegistered = true
        } else if (!want && observerRegistered) {
            mainHandler.removeCallbacks(debounceRunnable)
            appContext.contentResolver.unregisterContentObserver(observer)
            observerRegistered = false
        }
    }

    private fun hasReadContactsPermission(): Boolean =
        ContextCompat.checkSelfPermission(appContext, Manifest.permission.READ_CONTACTS) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
}
