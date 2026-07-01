package com.example.bingwahybrid.infrastructure.security.di

import com.example.bingwahybrid.domain.security.DeviceIdProvider
import com.example.bingwahybrid.domain.security.HashingService
import com.example.bingwahybrid.domain.security.PKIInitializer
import com.example.bingwahybrid.domain.security.PublicKeyProvider
import com.example.bingwahybrid.domain.security.SignatureVerifier
import com.example.bingwahybrid.domain.security.TokenRefreshService
import com.example.bingwahybrid.infrastructure.security.AndroidKeystoreDeviceIdProvider
import com.example.bingwahybrid.infrastructure.security.AndroidKeystorePKIInitializer
import com.example.bingwahybrid.infrastructure.security.AndroidKeystorePublicKeyProvider
import com.example.bingwahybrid.infrastructure.security.AndroidKeystoreSignatureVerifier
import com.example.bingwahybrid.infrastructure.security.Sha256HashingService
import com.example.bingwahybrid.infrastructure.security.TokenRefreshServiceImpl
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