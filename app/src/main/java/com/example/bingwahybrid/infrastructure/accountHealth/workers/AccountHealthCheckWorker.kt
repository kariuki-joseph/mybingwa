package com.example.bingwahybrid.infrastructure.accountHealth.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bingwahybrid.data.di.WorkerEntryPoint
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.offers.mappers.toDomain
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.enums.AccountHealthStatus
import com.example.bingwahybrid.domain.account.repository.AccountHealthRepository
import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionRepository
import com.example.bingwahybrid.domain.auth.usecase.LogoutUserUseCase
import com.example.bingwahybrid.domain.utils.AccountHealthHelper.generateHealthCheckPayload
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val TAG = "AccountHealthCheck"

class AccountHealthCheckWorker @Inject constructor(
    @ApplicationContext context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {
    private val apiService: ApiService
    private val authRepository: AuthRepository
    private val settingsRepository: SettingsRepository
    private val subscriptionRepository: SubscriptionRepository
    private val logoutUserUseCase: LogoutUserUseCase
    private val accountHealthRepository: AccountHealthRepository

    init {
        val entryPoint = EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        apiService = entryPoint.apiService()
        authRepository = entryPoint.authRepository()
        subscriptionRepository = entryPoint.subscriptionRepository()
        settingsRepository = entryPoint.settingsRepository()
        logoutUserUseCase = entryPoint.logoutUserUseCase()
        accountHealthRepository = entryPoint.accountHealthRepository()
    }

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                val healthCheckRequest = generateHealthCheckPayload(
                    settingsRepository = settingsRepository,
                    subscriptionRepository = subscriptionRepository
                )

                val response = apiService.checkAccountHealth(healthCheckRequest)

                if (!response.isSuccessful) {
                    throw Exception(
                        response.errorBody().toApiError()?.message
                            ?: "Error getting account health info"
                    )
                }

                val accountHealthResponse = response.body()?.data
                    ?: throw Exception("No health response from server. This is not your fault however")

                val accountHealth = accountHealthResponse.toDomain()
                accountHealthRepository.saveAccountHealth(accountHealth)

                when (accountHealth.healthStatus) {
                    AccountHealthStatus.SUSPENDED -> {
                        subscriptionRepository.clearSubscriptions()
                        logoutUserUseCase()
                    }

                    AccountHealthStatus.PAYMENT_PENDING -> {
                        subscriptionRepository.clearSubscriptions()
                    }

                    AccountHealthStatus.RESTRICTED -> {
                        Log.d(TAG, "User access is restricted.")
                    }

                    else -> {
                        Log.d(TAG, "User account is healthy.")
                    }
                }

                val isDeviceBackDated =
                    accountHealthRepository.isDeviceBackdated(accountHealth.serverTime)

                if (isDeviceBackDated) {
                    logoutUserUseCase()
                }

                Result.success()
            } catch (e: Exception) {
                Log.e(TAG, "Exception: ${e.message}")
                Result.failure()
            }
        }
    }

}
