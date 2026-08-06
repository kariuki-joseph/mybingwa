package com.onebingwa.app.infrastructure.security.di

import com.onebingwa.app.domain.security.DeviceIdProvider
import com.onebingwa.app.domain.security.HashingService
import com.onebingwa.app.domain.security.PKIInitializer
import com.onebingwa.app.domain.security.PublicKeyProvider
import com.onebingwa.app.domain.security.SignatureVerifier
import com.onebingwa.app.domain.security.TokenRefreshService
import com.onebingwa.app.infrastructure.security.AndroidKeystoreDeviceIdProvider
import com.onebingwa.app.infrastructure.security.AndroidKeystorePKIInitializer
import com.onebingwa.app.infrastructure.security.AndroidKeystorePublicKeyProvider
import com.onebingwa.app.infrastructure.security.AndroidKeystoreSignatureVerifier
import com.onebingwa.app.infrastructure.security.Sha256HashingService
import com.onebingwa.app.infrastructure.security.TokenRefreshServiceImpl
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
    abstract fun bindTokenRefreshService(
        tokenRefreshServiceImpl: TokenRefreshServiceImpl
    ): TokenRefreshService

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