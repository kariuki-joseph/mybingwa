package com.onebingwa.app.data.remote.api

import com.onebingwa.app.devices.infrastructure.dto.DeviceDto
import com.onebingwa.app.kubelet.infrastructure.dto.KubeletHeartbeatRequest
import com.onebingwa.app.messaging.infrastructure.response.CentrifugoConnectionTokenResponse
import com.onebingwa.app.messaging.infrastructure.requests.MessagingTokenRequest
import com.onebingwa.app.worker.infrastructure.dto.EnrollGroupDeviceRequest
import com.onebingwa.app.worker.infrastructure.dto.GroupEnrollmentDto
import com.onebingwa.app.worker.infrastructure.dto.GroupEnrollmentPreviewDto
import com.onebingwa.app.worker.infrastructure.dto.WorkerProfileDto
import com.onebingwa.app.offers.infrastructure.response.ApiOfferVerificationInfo
import com.onebingwa.app.successpatterns.infrastructure.dto.SuccessPatternConfigDto
import com.onebingwa.app.data.remote.api.response.ApiResponse
import com.onebingwa.app.data.remote.api.response.LatestAppVersionResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Url

/**
 * Retrofit surface aligned to the OneBingwa Nest backend (`/api/v1/...`)
 * for Android operating as a worker node, plus app-update (exception).
 */
interface ApiService {
    /** Exception: may land on OneBingwa later; not required to exist yet. */
    @GET("app-versions/latest")
    suspend fun getLatestAppVersion(): retrofit2.Response<ApiResponse<LatestAppVersionResponse>>

    @POST("api/v1/devices/claim")
    suspend fun claimDevice(): retrofit2.Response<ApiResponse<DeviceDto>>

    @POST("api/v1/devices/{deviceId}/heartbeat")
    suspend fun renewDeviceLease(
        @Path("deviceId") deviceId: String,
    ): retrofit2.Response<ApiResponse<DeviceDto>>

    @POST("api/v1/devices/{deviceId}/offline")
    suspend fun markDeviceOffline(
        @Path("deviceId") deviceId: String,
    ): retrofit2.Response<ApiResponse<DeviceDto>>

    @GET("api/v1/success-patterns")
    suspend fun getSuccessPatterns(): retrofit2.Response<ApiResponse<SuccessPatternConfigDto>>

    @GET
    suspend fun previewGroupEnrollment(
        @Url url: String,
    ): retrofit2.Response<ApiResponse<GroupEnrollmentPreviewDto>>

    @POST
    suspend fun enrollGroupDevice(
        @Url url: String,
        @Body body: EnrollGroupDeviceRequest,
    ): retrofit2.Response<ApiResponse<GroupEnrollmentDto>>

    @POST("api/v1/worker/heartbeat")
    suspend fun renewWorkerLease(
        @Body request: KubeletHeartbeatRequest,
    ): retrofit2.Response<ApiResponse<DeviceDto>>

    @POST("api/v1/worker/offline")
    suspend fun markWorkerOffline(): retrofit2.Response<ApiResponse<DeviceDto>>

    @GET("api/v1/worker/me")
    suspend fun getWorkerProfile(
        /** Value is the group namespace (k8s-style partition). Header name is still X-Group-Id on the wire. */
        @retrofit2.http.Header("X-Group-Id") namespace: String? = null,
    ): retrofit2.Response<ApiResponse<WorkerProfileDto>>

    @GET("api/v1/worker/offers")
    suspend fun getWorkerOffers(
        @retrofit2.http.Header("X-Group-Id") namespace: String? = null,
    ): retrofit2.Response<ApiResponse<List<ApiOfferVerificationInfo>>>

    @DELETE("api/v1/worker/groups/{namespace}")
    suspend fun leaveWorkerGroup(
        @Path("namespace") namespace: String,
        @retrofit2.http.Header("X-Group-Id") headerNamespace: String = namespace,
    ): retrofit2.Response<Unit>

    @POST("api/v1/worker/messaging/token")
    suspend fun getWorkerCentrifugoConnectionToken(
        @Body request: MessagingTokenRequest,
    ): retrofit2.Response<CentrifugoConnectionTokenResponse>
}
