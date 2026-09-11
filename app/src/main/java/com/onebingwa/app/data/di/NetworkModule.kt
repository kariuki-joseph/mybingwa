package com.onebingwa.app.data.di

import android.content.Context
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.infrastructure.socket.SocketServiceImpl
import com.onebingwa.app.data.updates.repository.AppUpdateRepositoryImpl
import com.onebingwa.app.data.hybridconnect.repository.HybridConnectRepositoryImpl
import com.onebingwa.app.domain.updates.repository.AppUpdateRepository
import com.onebingwa.app.domain.auth.repository.AuthRepository
import com.onebingwa.app.domain.statistics.repository.BalanceRepository
import com.onebingwa.app.domain.hybridconnect.repository.HybridConnectRepository
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import com.onebingwa.app.domain.statistics.repository.StatisticsRepository
import com.onebingwa.app.domain.security.TokenRefreshService
import com.onebingwa.app.domain.security.repository.TokenRepository
import com.onebingwa.app.domain.services.ConnectIdScheduler
import com.onebingwa.app.domain.socket.SocketService
import com.onebingwa.app.domain.app_lifecycle.interfaces.AppControl
import com.onebingwa.app.infrastructure.accountHealth.ConnectIdSchedulerImpl
import com.onebingwa.app.domain.sms.usecases.ExtractMessageDetailsUseCase
import com.onebingwa.app.domain.portal.SocketRelay
import com.onebingwa.app.domain.utils.Constants
import com.onebingwa.app.worker.domain.WorkerCredentialPort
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
        tokenRefreshService: TokenRefreshService,
        workerCredentials: WorkerCredentialPort,
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val authInterceptor = Interceptor { chain ->
            val requestBuilder = chain.request().newBuilder()
            val groupId = chain.request().header("X-Group-Id")
            val token = workerCredentials.getCredential(groupId)
                ?: workerCredentials.getCredential()
                ?: runBlocking { tokenRepository.getAccessToken() }
            if (!token.isNullOrEmpty()) {
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }
            val appVersion = Constants.APP_VERSION
            requestBuilder.addHeader("X-Client-Type", Constants.CLIENT_TYPE)
            requestBuilder.addHeader("X-Client-Version", appVersion)
            requestBuilder.addHeader("ngrok-skip-browser-warning", "1")

            chain.proceed(requestBuilder.build())
        }

        val tokenRefreshInterceptor = Interceptor { chain ->
            val request = chain.request()
            val response = chain.proceed(request)
            val authorization = request.header("Authorization").orEmpty()
            val isDeviceKey = authorization.contains("dk_live_") ||
                authorization.contains("dk_test_") ||
                workerCredentials.hasCredential()

            if (response.code == 401 &&
                !isDeviceKey &&
                !request.url.encodedPath.contains("auth/token")
            ) {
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
        offerRepository: OfferStorePort,
        socketRelays: Set<@JvmSuppressWildcards SocketRelay>,
    ): SocketService {
        return SocketServiceImpl(
            Constants.SOCKET_URL,
            settingsRepository,
            tokenRepository,
            extractMessageDetailsUseCase,
            authRepository,
            appControl,
            balanceRepository,
            statisticsRepository,
            offerRepository,
            socketRelays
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