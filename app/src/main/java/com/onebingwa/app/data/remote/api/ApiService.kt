package com.onebingwa.app.data.remote.api

import com.onebingwa.app.devices.infrastructure.dto.DeviceDto
import com.onebingwa.app.kubelet.infrastructure.dto.KubeletHeartbeatRequest
import com.onebingwa.app.messaging.infrastructure.http.response.CentrifugoConnectionTokenResponse
import com.onebingwa.app.messaging.infrastructure.centrifugo.requests.MessagingTokenRequest
import com.onebingwa.app.worker.infrastructure.dto.ConnectEnrollmentDto
import com.onebingwa.app.worker.infrastructure.dto.EnrollConnectDeviceRequest
import com.onebingwa.app.worker.infrastructure.dto.EnrollGroupDeviceRequest
import com.onebingwa.app.worker.infrastructure.dto.EnrollmentPreviewDto
import com.onebingwa.app.worker.infrastructure.dto.GroupEnrollmentDto
import com.onebingwa.app.worker.infrastructure.dto.AssignedWorkDto
import com.onebingwa.app.worker.infrastructure.dto.ClusterCapabilitiesDto
import com.onebingwa.app.worker.infrastructure.dto.ClusterOffers
import com.onebingwa.app.worker.infrastructure.dto.RenewLeaseRequest
import com.onebingwa.app.worker.infrastructure.dto.WorkerMeDto
import com.onebingwa.app.successpatterns.infrastructure.dto.SuccessPatternConfigDto
import com.onebingwa.app.data.remote.api.response.ApiResponse
import com.onebingwa.app.data.remote.api.response.LatestAppVersionResponse
import com.onebingwa.app.devices.infrastructure.dto.RegisterDeviceFcmTokenRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Url
import com.onebingwa.app.transactions.infrastructure.dto.UpdateTransactionResultDto
import com.onebingwa.app.transactions.infrastructure.dto.UpdateTransactionUssdDto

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

    @POST("api/v1/devices/{slug}/heartbeat")
    suspend fun renewDeviceLease(
        @Path("slug") slug: String,
    ): retrofit2.Response<ApiResponse<DeviceDto>>

    @POST("api/v1/devices/{slug}/offline")
    suspend fun markDeviceOffline(
        @Path("slug") slug: String,
    ): retrofit2.Response<ApiResponse<DeviceDto>>

    @PUT("api/v1/devices/me/fcm-token")
    suspend fun registerDeviceFcmToken(
        @Body body: RegisterDeviceFcmTokenRequest,
        @retrofit2.http.Header("X-Cluster-Id") clusterId: String? = null,
    ): retrofit2.Response<ApiResponse<Unit>>

    @GET("api/v1/success-patterns")
    suspend fun getSuccessPatterns(
        @retrofit2.http.Header("If-None-Match") ifNoneMatch: String? = null,
    ): retrofit2.Response<ApiResponse<SuccessPatternConfigDto>>

    @GET
    suspend fun previewEnrollment(
        @Url url: String,
    ): retrofit2.Response<ApiResponse<EnrollmentPreviewDto>>

    @POST
    suspend fun enrollGroupDevice(
        @Url url: String,
        @Body body: EnrollGroupDeviceRequest,
    ): retrofit2.Response<ApiResponse<GroupEnrollmentDto>>

    @POST
    suspend fun enrollConnectDevice(
        @Url url: String,
        @Body body: EnrollConnectDeviceRequest,
    ): retrofit2.Response<ApiResponse<ConnectEnrollmentDto>>

    @POST("api/v1/worker/heartbeat")
    suspend fun renewWorkerLease(
        @Body request: KubeletHeartbeatRequest,
    ): retrofit2.Response<ApiResponse<DeviceDto>>

    @POST("api/v1/worker/offline")
    suspend fun markWorkerOffline(): retrofit2.Response<ApiResponse<DeviceDto>>

    @GET("api/v1/worker/me")
    suspend fun getWorkerProfile(
        @retrofit2.http.Header("X-Cluster-Id") clusterId: String? = null,
    ): retrofit2.Response<ApiResponse<WorkerMeDto>>

    @GET("api/v1/worker/groups/{clusterId}/offers")
    suspend fun getClusterOffersDocument(
        @Path("clusterId") clusterId: String,
        @retrofit2.http.Header("If-None-Match") ifNoneMatch: String? = null,
        @retrofit2.http.Header("X-Cluster-Id") headerClusterId: String = clusterId,
    ): retrofit2.Response<ApiResponse<ClusterOffers>>

    @GET("api/v1/worker/groups/{clusterId}/capabilities")
    suspend fun getClusterCapabilities(
        @Path("clusterId") clusterId: String,
        @retrofit2.http.Header("If-None-Match") ifNoneMatch: String? = null,
        @retrofit2.http.Header("X-Cluster-Id") headerClusterId: String = clusterId,
    ): retrofit2.Response<ApiResponse<ClusterCapabilitiesDto>>

    @GET("api/v1/worker/work")
    suspend fun getAssignedWork(): retrofit2.Response<ApiResponse<List<AssignedWorkDto>>>

    @POST("api/v1/worker/work/{jobId}/lease")
    suspend fun renewWorkLease(
        @Path("jobId") jobId: String,
        @Body body: RenewLeaseRequest,
    ): retrofit2.Response<ApiResponse<Unit>>

    @GET
    suspend fun getClusterOffers(
        @Url url: String,
        @retrofit2.http.Header("X-Cluster-Id") clusterId: String,
    ): retrofit2.Response<ApiResponse<ClusterOffers>>

    @DELETE("api/v1/worker/clusters/{clusterId}")
    suspend fun leaveWorkerCluster(
        @Path("clusterId") clusterId: String,
        @retrofit2.http.Header("X-Cluster-Id") headerClusterId: String = clusterId,
    ): retrofit2.Response<Unit>

    @DELETE("api/v1/connect/me")
    suspend fun disconnectConnect(
        @retrofit2.http.Header("X-Cluster-Id") clusterId: String,
    ): retrofit2.Response<ApiResponse<Unit>>

    @POST("api/v1/worker/messaging/token")
    suspend fun getWorkerCentrifugoConnectionToken(
        @Body request: MessagingTokenRequest,
    ): retrofit2.Response<CentrifugoConnectionTokenResponse>

    @POST("api/v1/worker/commands/{commandId}/ack")
    suspend fun ackWorkerCommand(
        @Path("commandId") commandId: String,
    ): retrofit2.Response<ApiResponse<Unit>>

    /** Path [id] is the **server** transaction id, never the local Room UUID. */
    @PATCH("api/v1/transactions/{id}/result")
    suspend fun updateTransactionResult(
        @Path("id") id: String,
        @Body body: UpdateTransactionResultDto,
        @retrofit2.http.Header("X-Cluster-Id") clusterId: String? = null,
    ): retrofit2.Response<Unit>

    /** Path [id] is the **server** transaction id; appends USSD screen without changing status. */
    @PATCH("api/v1/transactions/{id}/ussd")
    suspend fun updateTransactionUssd(
        @Path("id") id: String,
        @Body body: UpdateTransactionUssdDto,
        @retrofit2.http.Header("X-Cluster-Id") clusterId: String? = null,
    ): retrofit2.Response<Unit>
}
