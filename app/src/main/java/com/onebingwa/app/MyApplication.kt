package com.onebingwa.app

import android.app.Application
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.onebingwa.app.applifecycle.domain.AppLifecycleManager
import com.onebingwa.app.security.domain.PKIInitializer
import com.onebingwa.app.security.domain.PublicKeyProvider
import com.onebingwa.app.contacts.infrastructure.PhonebookContactsSyncCoordinator
import com.onebingwa.app.contacts.infrastructure.workers.PhonebookDailySyncWorkManager
import com.onebingwa.app.featureflags.infrastructure.UnleashUserContext
import com.onebingwa.app.messaging.infrastructure.FcmTokenRegistrationHelper
import dagger.hilt.android.HiltAndroidApp
import io.getunleash.android.Unleash
import javax.inject.Inject

@HiltAndroidApp
class MyApplication : Application(), Configuration.Provider {
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var pkiInitializer: PKIInitializer

    @Inject
    lateinit var publicKeyProvider: PublicKeyProvider

    @Inject
    lateinit var fcmTokenRegistrationHelper: FcmTokenRegistrationHelper

    @Inject
    lateinit var phonebookContactsSyncCoordinator: PhonebookContactsSyncCoordinator

    @Inject
    lateinit var unleash: Unleash

    @Inject
    lateinit var unleashUserContext: UnleashUserContext

    @Inject
    lateinit var appLifecycleManager: AppLifecycleManager

    override fun onCreate() {
        super.onCreate()

        unleashUserContext.start()
        initializePKI()
        registerFcmToken()
        appLifecycleManager.start()
        PhonebookDailySyncWorkManager.schedule(this)
        phonebookContactsSyncCoordinator.start()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    private fun initializePKI() {
        try {
            pkiInitializer.ensureInitialized()
        } catch (e: Exception) {
            Log.e("MyApplication", "Failed to initialize PKI", e)
        }
    }

    private fun registerFcmToken() {
        fcmTokenRegistrationHelper.registerFcmToken()
    }

    override fun onTerminate() {
        super.onTerminate()
        unleash.close()
    }
}