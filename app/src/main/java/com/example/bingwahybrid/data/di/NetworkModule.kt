package com.example.bingwahybrid.data.di

import android.content.Context
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.infrastructure.socket.SocketServiceImpl
import com.example.bingwahybrid.data.updates.repository.AppUpdateRepositoryImpl
import com.example.bingwahybrid.data.repository.HybridConnectRepositoryImpl
import com.example.bingwahybrid.domain.repository.AppUpdateRepository
import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.BalanceRepository
import com.example.bingwahybrid.domain.repository.HybridConnectRepository
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.StatisticsRepository
import com.example.bingwahybrid.domain.security.TokenRefreshService
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import com.example.bingwahybrid.domain.services.ConnectIdScheduler
import com.example.bingwahybrid.domain.socket.SocketService
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.infrastructure.accountHealth.ConnectIdSchedulerImpl
import com.example.bingwahybrid.domain.usecase.ExtractMessageDetailsUseCase
import com.example.bingwahybrid.domain.portal.SocketRelay
import com.example.bingwahybrid.domain.utils.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private val BASE_URL = Constants.BASE_URL

    @Provides
    @Singleton
    fun provideOkHttpClient(
        tokenRepository: TokenRepository,
        tokenRefreshService: TokenRefreshService
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val authInterceptor = Interceptor { chain ->
            val requestBuilder = chain.request().newBuilder()
            val token = runBlocking { tokenRepository.getAccessToken() }
            if (!token.isNullOrEmpty()) {
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }
            val appVersion = Constants.APP_VERSION
            requestBuilder.addHeader("X-Client-Type", "BingwaHybrid")
            requestBuilder.addHeader("X-Client-Version", appVersion)

            chain.proceed(requestBuilder.build())
        }

        val tokenRefreshInterceptor = Interceptor { chain ->
            val request = chain.request()
            val response = chain.proceed(request)

            if (response.code == 401 && !request.url.encodedPath.contains("auth/token")) {
                response.body.let { body ->
                    try {
                        body.bytes()
                    } catch (e: Exception) {
                    }
                    body.close()
                }

                val refreshToken = runBlocking { tokenRepository.getRefreshToken() }
                if (refreshToken != null) {
                    try {
                        val refreshSuccess =
                            runBlocking { tokenRefreshService.refreshAccessToken() }

                        if (refreshSuccess) {
                            val newToken = runBlocking { tokenRepository.getAccessToken() }
                            if (!newToken.isNullOrEmpty()) {
                                val newRequest = request.newBuilder()
                                    .header("Authorization", "Bearer $newToken")
                                    .build()

                                return@Interceptor chain.proceed(newRequest)
                            }
                        }
                    } catch (_: Exception) {
                        runBlocking { tokenRepository.clearAll() }
                    }
                } else {
                    runBlocking { tokenRepository.clearAll() }
                }

                return@Interceptor response.newBuilder()
                    .body(ResponseBody.create(null, ByteArray(0)))
                    .build()
            }

            response
        }

        return OkHttpClient.Builder()
            .connectTimeout(45, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor)
            .addInterceptor(tokenRefreshInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSocketService(
        settingsRepository: SettingsRepository,
        tokenRepository: TokenRepository,
        extractMessageDetailsUseCase: ExtractMessageDetailsUseCase,
        authRepository: AuthRepository,
        appControl: AppControl,
        balanceRepository: BalanceRepository,
        statisticsRepository: StatisticsRepository,
        offerRepository: OfferRepository,
        socketRelays: Set<@JvmSuppressWildcards SocketRelay>,
        hybridConnectWebSocketClient: HybridConnectWebSocketClient,
        connectionManager: com.example.bingwahybrid.domain.devices.ConnectionManager,
        linkedDevicesRepository: com.example.bingwahybrid.domain.devices.repository.LinkedDevicesRepository
    ): SocketService {
        return SocketServiceImpl(
            BASE_URL,
            settingsRepository,
            tokenRepository,
            extractMessageDetailsUseCase,
            authRepository,
            appControl,
            balanceRepository,
            statisticsRepository,
            offerRepository,
            socketRelays,
            hybridConnectWebSocketClient,
            connectionManager,
            linkedDevicesRepository
        )
    }

    @Provides
    @Singleton
    fun provideHybridConnectRepository(
        apiService: ApiService,
        settingsRepository: SettingsRepository,
    ): HybridConnectRepository {
        return HybridConnectRepositoryImpl(apiService, settingsRepository)
    }


    @Provides
    @Singleton
    fun provideAppUpdateRepository(
        @ApplicationContext context: Context,
        apiService: ApiService,
        settingsRepository: SettingsRepository,
    ): AppUpdateRepository {
        return AppUpdateRepositoryImpl(context, apiService, settingsRepository)
    }

    @Provides
    @Singleton
    fun provideConnectIdScheduler(
        @ApplicationContext context: Context
    ): ConnectIdScheduler {
        return ConnectIdSchedulerImpl(context)
    }
}