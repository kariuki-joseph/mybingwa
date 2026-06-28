package com.example.bingwahybrid

import android.app.Application
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.domain.security.PKIInitializer
import com.example.bingwahybrid.domain.security.PublicKeyProvider
import com.example.bingwahybrid.infrastructure.contacts.PhonebookContactsSyncCoordinator
import com.example.bingwahybrid.infrastructure.contacts.workers.PhonebookDailySyncWorkManager
import com.example.bingwahybrid.infrastructure.featureflags.UnleashUserContext
import com.example.bingwahybrid.infrastructure.messaging.FcmTokenRegistrationHelper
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

    override fun onCreate() {
        super.onCreate()

        unleashUserContext.start()
        initializePKI()
        registerFcmToken()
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