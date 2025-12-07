package com.example.bingwahybrid

import android.app.Application
import android.util.Base64
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.bingwahybrid.domain.security.PKIInitializer
import com.example.bingwahybrid.domain.security.PublicKeyProvider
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
    
    override fun onCreate() {
        super.onCreate()

        initializePKI()
    }
    
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    private fun initializePKI() {
        try {
            pkiInitializer.ensureInitialized()
            val base64 = Base64.encodeToString(publicKeyProvider.getLocalPublicKey(), Base64.NO_WRAP)
            Log.d("MyApplication", "Public Key: $base64")
        } catch (e: Exception) {
            Log.e("MyApplication", "Failed to initialize PKI", e)
        }
    }
}