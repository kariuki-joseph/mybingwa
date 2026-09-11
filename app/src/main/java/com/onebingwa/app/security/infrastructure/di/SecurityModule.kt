package com.onebingwa.app.security.infrastructure.di

import com.onebingwa.app.security.domain.DeviceIdProvider
import com.onebingwa.app.security.domain.HashingService
import com.onebingwa.app.security.domain.PKIInitializer
import com.onebingwa.app.security.domain.PublicKeyProvider
import com.onebingwa.app.security.domain.SignatureVerifier
import com.onebingwa.app.security.infrastructure.AndroidKeystoreDeviceIdProvider
import com.onebingwa.app.security.infrastructure.AndroidKeystorePKIInitializer
import com.onebingwa.app.security.infrastructure.AndroidKeystorePublicKeyProvider
import com.onebingwa.app.security.infrastructure.AndroidKeystoreSignatureVerifier
import com.onebingwa.app.security.infrastructure.Sha256HashingService
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SecurityModule {

    @Binds
    @Singleton
    abstract fun bindPublicKeyProvider(
        androidKeystorePublicKeyProvider: AndroidKeystorePublicKeyProvider
    ): PublicKeyProvider

    @Binds
    @Singleton
    abstract fun bindSignatureVerifier(
        androidKeystoreSignatureVerifier: AndroidKeystoreSignatureVerifier
    ): SignatureVerifier

    @Binds
    @Singleton
    abstract fun bindDeviceIdProvider(
        androidKeystoreDeviceIdProvider: AndroidKeystoreDeviceIdProvider
    ): DeviceIdProvider

    @Binds
    @Singleton
    abstract fun bindHashingService(
        impl: Sha256HashingService
    ): HashingService

    companion object {
        @Provides
        @Singleton
        fun providePKIInitializer(): PKIInitializer {
            return AndroidKeystorePKIInitializer()
        }
    }
}
