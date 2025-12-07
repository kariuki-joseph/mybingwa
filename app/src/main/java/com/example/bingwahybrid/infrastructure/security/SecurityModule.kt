package com.example.bingwahybrid.infrastructure.security

import com.example.bingwahybrid.domain.security.PKIInitializer
import com.example.bingwahybrid.domain.security.PublicKeyProvider
import com.example.bingwahybrid.domain.security.SignatureVerifier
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

    companion object {
        @Provides
        @Singleton
        fun providePKIInitializer(): PKIInitializer {
            return AndroidKeystorePKIInitializer()
        }
    }
}

