package com.onebingwa.app.data.di

import android.content.Context
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.updates.infrastructure.repository.AppUpdateRepositoryImpl
import com.onebingwa.app.updates.domain.repository.AppUpdateRepository
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.domain.utils.Constants
import com.onebingwa.app.ports.outbound.WorkerCredentialPort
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
    fun provideOkHttpClient(
        workerCredentials: WorkerCredentialPort,
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val authInterceptor = Interceptor { chain ->
            val requestBuilder = chain.request().newBuilder()
            val clusterId = chain.request().header("X-Cluster-Id")
                ?: chain.request().header("X-Group-Id")
            val token = workerCredentials.getCredential(clusterId)
                ?: workerCredentials.getCredential()
            if (!token.isNullOrEmpty()) {
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }
            val appVersion = Constants.APP_VERSION
            requestBuilder.addHeader("X-Client-Type", Constants.CLIENT_TYPE)
            requestBuilder.addHeader("X-Client-Version", appVersion)
            requestBuilder.addHeader("ngrok-skip-browser-warning", "1")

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
    fun provideAppUpdateRepository(
        @ApplicationContext context: Context,
        apiService: ApiService,
        settingsRepository: SettingsRepository,
    ): AppUpdateRepository {
        return AppUpdateRepositoryImpl(context, apiService, settingsRepository)
    }
}
