package com.example.bingwahybrid.data.di

import android.content.Context
import com.example.bingwahybrid.domain.repository.AppUpdateRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.SubscriptionPackageRepository
import com.example.bingwahybrid.domain.repository.SubscriptionPlanRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.repository.UssdSessionManager
import com.example.bingwahybrid.domain.repository.UssdStepsRepository
import com.example.bingwahybrid.domain.usecase.DialUssdUseCase
import com.example.bingwahybrid.domain.usecase.FormatUssdUseCase
import com.example.bingwahybrid.domain.usecase.GetTransactionUseCase
import com.example.bingwahybrid.domain.usecase.IncrementAgentCommissionUseCase
import com.example.bingwahybrid.domain.usecase.SendAutoReplyMessageUseCase
import com.example.bingwahybrid.domain.usecase.SubscriptionIdFetcherUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WorkerEntryPoint {
    fun transactionRepository(): TransactionRepository
    fun prefsRepository(): SettingsRepository
    fun getTransactionUseCase(): GetTransactionUseCase
    fun getUpdateTransactionUseCase(): UpdateTransactionUseCase
    fun incrementAgentCommissionUseCase(): IncrementAgentCommissionUseCase
    fun sendAutoReplyMessageUseCase(): SendAutoReplyMessageUseCase
    fun subscriptionPlanRepository(): SubscriptionPlanRepository
    fun subscriptionPackageRepository(): SubscriptionPackageRepository
    fun subscriptionIdFetcherUseCase(): SubscriptionIdFetcherUseCase
    fun formatUssdUseCase(): FormatUssdUseCase
    fun dialUssdUseCase(): DialUssdUseCase
    fun appUpdateRepository(): AppUpdateRepository
    fun applicationContext(): Context
    fun ussdSessionManager(): UssdSessionManager
    fun ussdStepsRepository(): UssdStepsRepository
}