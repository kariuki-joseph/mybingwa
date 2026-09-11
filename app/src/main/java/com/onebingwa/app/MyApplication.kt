package com.onebingwa.app

import android.app.Application
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.onebingwa.app.domain.app_lifecycle.AppLifecycleManager
import com.onebingwa.app.domain.hybridconnect.HybridConnectWebSocketClient
import com.onebingwa.app.domain.security.PKIInitializer
import com.onebingwa.app.domain.security.PublicKeyProvider
import com.onebingwa.app.infrastructure.contacts.PhonebookContactsSyncCoordinator
import com.onebingwa.app.infrastructure.contacts.workers.PhonebookDailySyncWorkManager
import com.onebingwa.app.infrastructure.featureflags.UnleashUserContext
import com.onebingwa.app.infrastructure.messaging.FcmTokenRegistrationHelper
import dagger.hilt.android.HiltAndroidApp
import io.getunleash.android.Unleash
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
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
    lateinit var hybridConnectWebSocketClient: HybridConnectWebSocketClient

    @Inject
    lateinit var applicationScope: CoroutineScope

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
        reconnectHybridConnectServers()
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

    private fun reconnectHybridConnectServers() {
        applicationScope.launch(Dispatchers.IO) {
            runCatching {
                hybridConnectWebSocketClient.reconnectAllLinkedDevices()
            }.onFailure { e ->
                Log.e("MyApplication", "HybridConnect startup reconnect failed", e)
            }
        }
    }
}