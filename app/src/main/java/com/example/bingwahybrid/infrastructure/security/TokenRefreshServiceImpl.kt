package com.example.bingwahybrid.infrastructure.security

import android.util.Log
import com.example.bingwahybrid.data.auth.requests.RefreshAccessTokenRequest
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.security.DeviceIdProvider
import com.example.bingwahybrid.domain.security.TokenRefreshService
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import com.example.bingwahybrid.domain.utils.Constants
import com.example.bingwahybrid.domain.utils.DeviceUtils
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "TokenRefreshService"

@Singleton
class TokenRefreshServiceImpl @Inject constructor(
    private val tokenRepository: TokenRepository,
    private val deviceIdProvider: DeviceIdProvider
) : TokenRefreshService {

    private val refreshApiService: ApiService by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val refreshHeadersInterceptor = Interceptor { chain ->
            val requestBuilder = chain.request().newBuilder()
            requestBuilder.addHeader("X-Client-Type", "BingwaHybrid")
            requestBuilder.addHeader("X-Client-Version", Constants.APP_VERSION)
            chain.proceed(requestBuilder.build())
        }

        val refreshClient = OkHttpClient.Builder()
            .connectTimeout(45, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .addInterceptor(refreshHeadersInterceptor)
            .build()

        val refreshRetrofit = Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(refreshClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        refreshRetrofit.create(ApiService::class.java)
    }

    override suspend fun refreshAccessToken(): Boolean {
        val refreshToken = tokenRepository.getRefreshToken()
        if (refreshToken == null) {
            return false
        }

        val deviceId = deviceIdProvider.getDeviceId()
        val userAgent =
            "${Constants.CLIENT_TYPE}/${Constants.APP_VERSION} ${DeviceUtils.getDeviceModel()}"

        val refreshRequest = RefreshAccessTokenRequest(
            refreshToken = refreshToken,
            deviceId = deviceId,
            userAgent = userAgent
        )

        val refreshResponse = refreshApiService.refreshAccessToken(refreshRequest)

        if (refreshResponse.isSuccessful && refreshResponse.body() != null) {
            val refreshData = refreshResponse.body()!!.data
                ?: return false
            tokenRepository.saveAccessToken(refreshData.accessToken)
            tokenRepository.saveRefreshToken(refreshData.refreshToken)
            return true
        } else {
            val message = refreshResponse.errorBody()?.toApiError()?.message
                ?: "Unknown error"
            throw Exception(message)
        }
    }
}

