package com.example.bingwahybrid

import android.app.Application
import android.util.Base64
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.bingwahybrid.domain.security.PKIInitializer
import com.example.bingwahybrid.domain.security.PublicKeyProvider
import com.example.bingwahybrid.infrastructure.messaging.FcmTokenRegistrationHelper
import dagger.hilt.android.HiltAndroidApp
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

    override fun onCreate() {
        super.onCreate()

        initializePKI()
        registerFcmToken()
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
}