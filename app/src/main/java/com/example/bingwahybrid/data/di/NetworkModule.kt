package com.example.bingwahybrid.data.di

import android.content.Context
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.data.remote.socket.SocketServiceImpl
import com.example.bingwahybrid.data.repository.AppUpdateRepositoryImpl
import com.example.bingwahybrid.data.repository.HybridConnectRepositoryImpl
import com.example.bingwahybrid.domain.repository.AppUpdateRepository
import com.example.bingwahybrid.domain.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.BalanceRepository
import com.example.bingwahybrid.domain.repository.HybridConnectRepository
import com.example.bingwahybrid.domain.repository.OfferRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.StatisticsRepository
import com.example.bingwahybrid.domain.services.SocketService
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import com.example.bingwahybrid.domain.usecase.ExtractMessageDetailsUseCase
import com.example.bingwahybrid.domain.usecase.portal.SocketRelay
import com.example.bingwahybrid.domain.utils.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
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
    fun provideOkHttpClient(settingsRepository: SettingsRepository): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val authInterceptor = Interceptor { chain ->
            val requestBuilder = chain.request().newBuilder()
            val token = settingsRepository.getAccessToken()
            if (token.isNotEmpty()) {
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }
            val appVersion = Constants.APP_VERSION
            requestBuilder.addHeader("X-Client-Type", "BingwaHybrid")
            requestBuilder.addHeader("X-Client-Version", appVersion)

            chain.proceed(requestBuilder.build())
        }

        return OkHttpClient.Builder()
            .connectTimeout(45, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor)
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
        extractMessageDetailsUseCase: ExtractMessageDetailsUseCase,
        authRepository: AuthRepository,
        appControl: AppControl,
        balanceRepository: BalanceRepository,
        statisticsRepository: StatisticsRepository,
        offerRepository: OfferRepository,
        socketRelays: Set<@JvmSuppressWildcards SocketRelay>
    ): SocketService {
        return SocketServiceImpl(
            BASE_URL,
            settingsRepository,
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
}