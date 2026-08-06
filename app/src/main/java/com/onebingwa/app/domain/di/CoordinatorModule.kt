package com.onebingwa.app.domain.di

import com.onebingwa.app.domain.subscriptions.repository.PaymentRepository
import com.onebingwa.app.domain.auth.usecase.LoginCoordinator
import com.onebingwa.app.domain.auth.usecase.LoginUserUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CoordinatorModule {
    @Provides
    @Singleton
    fun provideLoginCoordinator(
        loginUserUseCase: LoginUserUseCase,
        paymentRepository: PaymentRepository
    ): LoginCoordinator {
        return LoginCoordinator(
            loginUserUseCase,
            paymentRepository
        )
    }
}