package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.enums.SimCard
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.ProcessingMode
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val isAppActive: StateFlow<Boolean>
    val processingMode: StateFlow<ProcessingMode>
    suspend fun saveSetting(setting: AppSetting, value: String)
    suspend fun getSetting(setting: AppSetting): String
    suspend fun deleteSetting(setting: AppSetting)
    suspend fun setOnBoardingCompleted()
    suspend fun isOnBoardingCompleted(): Boolean
    suspend fun setUssdSimCard(simCard: SimCard)
    suspend fun getUssdSimCard(): SimCard
    suspend fun setPaymentSimCards(simCards: List<SimCard>)
    suspend fun getPaymentsSimCards(): List<SimCard>
    suspend fun setAppActive(isActive: Boolean)
    fun isAppActive(): Boolean
    suspend fun saveAccessToken(token: String)
    fun getAccessToken(): String
    suspend fun getProcessingMode(): ProcessingMode
    suspend fun setProcessingMode(processingMode: ProcessingMode)
    suspend fun getMaxUssdRetries(): Int
}