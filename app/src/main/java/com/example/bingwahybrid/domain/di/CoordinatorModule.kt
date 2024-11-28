package com.example.bingwahybrid.domain.di

import com.example.bingwahybrid.domain.usecase.LoginCoordinator
import com.example.bingwahybrid.domain.usecase.LoginUserUseCase
import com.example.bingwahybrid.domain.usecase.UpdateSiteLinkUseCase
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
        updateSiteLinkUseCase: UpdateSiteLinkUseCase,

        ): LoginCoordinator {
        return LoginCoordinator(loginUserUseCase, updateSiteLinkUseCase)
    }
}