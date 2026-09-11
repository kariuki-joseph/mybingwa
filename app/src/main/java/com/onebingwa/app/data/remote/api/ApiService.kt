package com.onebingwa.app.data.remote.api

import com.onebingwa.app.data.auth.requests.RefreshAccessTokenRequest
import com.onebingwa.app.data.auth.requests.ResendOtpRequest
import com.onebingwa.app.data.auth.requests.SignInRequest
import com.onebingwa.app.data.auth.requests.SignUpRequest
import com.onebingwa.app.data.auth.requests.UpdatePinRequest
import com.onebingwa.app.data.auth.requests.UpdateProfileRequest
import com.onebingwa.app.data.auth.requests.VerifyOtpRequest
import com.onebingwa.app.data.auth.response.ApiUser
import com.onebingwa.app.data.auth.response.AuthenticationResponse
import com.onebingwa.app.data.devices.requests.UpdateDeviceTokenRequest
import com.onebingwa.app.data.devices.response.DeviceResponse
import com.onebingwa.app.data.devices.response.UpdateDeviceTokenResponse
import com.onebingwa.app.devices.infrastructure.dto.DeviceDto
import com.onebingwa.app.kubelet.infrastructure.dto.KubeletHeartbeatRequest
import com.onebingwa.app.data.features.response.FeaturePassResponse
import com.onebingwa.app.data.features.response.FeatureResponse
import com.onebingwa.app.data.messaging.requests.FcmMessageRequest
import com.onebingwa.app.data.messaging.response.CentrifugoConnectionTokenResponse
import com.onebingwa.app.data.messaging.requests.MessagingTokenRequest
import com.onebingwa.app.worker.infrastructure.dto.EnrollGroupDeviceRequest
import com.onebingwa.app.worker.infrastructure.dto.GroupEnrollmentDto
import com.onebingwa.app.worker.infrastructure.dto.GroupEnrollmentPreviewDto
import com.onebingwa.app.worker.infrastructure.dto.WorkerProfileDto
import com.onebingwa.app.offers.infrastructure.request.OfferChannelDto
import com.onebingwa.app.offers.infrastructure.request.SyncOfferRequest
import com.onebingwa.app.offers.infrastructure.response.ApiOffer
import com.onebingwa.app.offers.infrastructure.response.ApiOfferVerificationInfo
import com.onebingwa.app.successpatterns.infrastructure.dto.SuccessPatternConfigDto
import com.onebingwa.app.data.remote.api.request.AccountHealthRequest
import com.onebingwa.app.data.remote.api.request.AddRemoteOfferRequest
import com.onebingwa.app.data.remote.api.request.RedeemCouponRequest
import com.onebingwa.app.data.remote.api.request.StkRequest
import com.onebingwa.app.data.remote.api.response.AccountHealthResponse
import com.onebingwa.app.data.remote.api.response.AdminPhoneResponse
import com.onebingwa.app.data.remote.api.response.ApiResponse
import com.onebingwa.app.data.remote.api.response.CommissionRateResponse
import com.onebingwa.app.data.remote.api.response.HybridConnectResponse
import com.onebingwa.app.data.remote.api.response.LatestAppVersionResponse
import com.onebingwa.app.data.remote.api.response.RedeemCouponResult
import com.onebingwa.app.data.remote.api.response.ResendOtpResponse
import com.onebingwa.app.data.remote.api.response.SubscriptionPackageResponse
import com.onebingwa.app.data.sitelink.requests.CreateSiteLinkRequest
import com.onebingwa.app.data.sitelink.requests.UpdateSiteLinkOfferRequest
import com.onebingwa.app.data.sitelink.requests.UpdateSiteLinkRequest
import com.onebingwa.app.data.sitelink.response.SiteLinkDetailsResponse
import com.onebingwa.app.data.sitelink.response.SiteLinkResponse
import com.onebingwa.app.data.sitelink.response.UsernameAvailabilityResponse
import com.onebingwa.app.data.subscriptions.requests.SignExistingSubscriptionRequest
import com.onebingwa.app.data.subscriptions.requests.SubscriptionRequest
import com.onebingwa.app.data.subscriptions.response.SignedSubscriptionResponse
import com.onebingwa.app.domain.auth.models.AuthToken
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface ApiService {
    @POST("api/v1/auth/register")
    suspend fun signUp(
        @Body request: SignUpRequest,
    ): retrofit2.Response<ApiResponse<AuthenticationResponse>>

    @POST("api/v1/auth/login")
    suspend fun signIn(
        @Body request: SignInRequest,
    ): retrofit2.Response<ApiResponse<AuthenticationResponse>>

    @POST("api/v1/auth/verify")
    suspend fun verifyOtp(
        @Body request: VerifyOtpRequest,
    ): retrofit2.Response<ApiResponse<AuthToken>>

    @POST("resendcode")
    suspend fun resendOtp(
        @Body request: ResendOtpRequest,
    ): retrofit2.Response<ApiResponse<ResendOtpResponse>>

    @PUT("updatePin")
    suspend fun updatePin(
        @Body request: UpdatePinRequest
    ): retrofit2.Response<ApiResponse<Unit>>

    @POST("api/v1/auth/refresh")
    suspend fun refreshAccessToken(
        @Body request: RefreshAccessTokenRequest
    ): retrofit2.Response<ApiResponse<AuthenticationResponse>>

    @POST("api/v1/auth/logout")
    suspend fun logout(): retrofit2.Response<Unit>

    @GET("api/v1/users/me")
    suspend fun getMyProfile(): retrofit2.Response<ApiResponse<ApiUser>>

    @POST("stk")
    suspend fun sendStkPush(
        @Body stkRequest: StkRequest,
    ): retrofit2.Response<ApiResponse<Unit>>

    @GET("rates")
    suspend fun getCommissionRates(): retrofit2.Response<ApiResponse<List<CommissionRateResponse>>>

    @DELETE("offers/{offerId}")
    suspend fun deleteSiteLinkOffer(
        @Path("offerId") offerId: String
    ): retrofit2.Response<ApiResponse<Unit>>

    @PUT("offers/{offerId}")
    suspend fun updateSiteLinkOffer(
        @Path("offerId") offerId: String,
        @Body request: UpdateSiteLinkOfferRequest
    ): retrofit2.Response<ApiResponse<Unit>>

    @POST("offers")
    suspend fun addOffer(
        @Body request: AddRemoteOfferRequest
    ): retrofit2.Response<ApiResponse<Unit>>

    @GET("offers/agent/me")
    suspend fun getMyOffers(
        @Query("channel") channel: String? = null
    ): retrofit2.Response<ApiResponse<List<ApiOffer>>>

    @POST("offers")
    suspend fun syncOffer(
        @Body request: SyncOfferRequest
    ): retrofit2.Response<ApiResponse<Unit>>

    @DELETE("offers/{offerId}")
    suspend fun deleteOffer(
        @Path("offerId") offerId: String
    )

    @PATCH("offers/{offerId}/channels/add")
    suspend fun addOfferChannel(
        @Path("offerId") offerId: String,
        @Body request: OfferChannelDto
    ): retrofit2.Response<ApiResponse<Unit>>

    @PATCH("offers/{offerId}/channels/remove")
    suspend fun removeOfferChannel(
        @Path("offerId") offerId: String,
        @Body request: OfferChannelDto
    ): retrofit2.Response<ApiResponse<Unit>>

    @GET("packages")
    suspend fun getSubscriptionPackages(): retrofit2.Response<ApiResponse<List<SubscriptionPackageResponse>>>

    @POST("api/v1/subscriptions/renew")
    suspend fun requestNewSubscription(
        @Body request: SubscriptionRequest
    ): retrofit2.Response<SignedSubscriptionResponse>

    @POST("api/v1/subscriptions/sign")
    suspend fun signExistingSubscription(
        @Body request: SignExistingSubscriptionRequest
    ): retrofit2.Response<SignedSubscriptionResponse>

    @PUT("manage/agent/{agentId}")
    suspend fun updateProfile(
        @Path("agentId") agentId: String,
        @Body request: UpdateProfileRequest
    ): retrofit2.Response<ApiResponse<Unit>>

    @POST("sitelink")
    suspend fun createSiteLink(
        @Body createSiteLinkRequest: CreateSiteLinkRequest,
    ): retrofit2.Response<ApiResponse<SiteLinkResponse>>

    @DELETE("sitelink/{siteLinkId}")
    suspend fun deleteSiteLink(
        @Path("siteLinkId") siteLinkId: String
    ): retrofit2.Response<ApiResponse<Unit>>

    @PUT("sitelink/{siteLinkId}")
    suspend fun updateSiteLink(
        @Path("siteLinkId") sitLinkId: String,
        @Body request: UpdateSiteLinkRequest
    ): retrofit2.Response<ApiResponse<Unit>>

    @POST("sitelink/{linkId}/activate")
    suspend fun activateSiteLink(
        @Path("linkId") linkId: String
    ): retrofit2.Response<ApiResponse<Unit>>

    @POST("sitelink/{linkId}/deactivate")
    suspend fun deactivateSiteLink(
        @Path("linkId") linkId: String
    ): retrofit2.Response<ApiResponse<Unit>>

    @GET("sitelink/{linkId}")
    suspend fun getSiteLinkDetails(
        @Path("linkId") linkId: String
    ): retrofit2.Response<ApiResponse<SiteLinkDetailsResponse>>

    @GET("sitelink/username/{username}/check")
    suspend fun checkUsernameAvailability(
        @Path("username") username: String
    ): retrofit2.Response<ApiResponse<UsernameAvailabilityResponse>>

    @GET("me/sitelink")
    suspend fun getMySiteLink(): retrofit2.Response<ApiResponse<SiteLinkResponse>>

    // ==== ADMIN PHONE NUMBERS ==== //
    @GET("subscriptionNumbers")
    suspend fun getSubscriptionNumbers(
        @Query("isNew") isNew: Boolean = true
    ): retrofit2.Response<ApiResponse<List<AdminPhoneResponse>>>

    @GET("sitelinkNumbers")
    suspend fun getSiteLinkNumbers(): retrofit2.Response<ApiResponse<List<AdminPhoneResponse>>>

    @POST("hybrid-connect/generate")
    suspend fun generateHybridConnectId(): retrofit2.Response<ApiResponse<HybridConnectResponse>>

    @GET("app-versions/latest")
    suspend fun getLatestAppVersion(): retrofit2.Response<ApiResponse<LatestAppVersionResponse>>

    @POST("health")
    suspend fun checkAccountHealth(
        @Body request: AccountHealthRequest
    ): retrofit2.Response<ApiResponse<AccountHealthResponse>>

    @POST("coupons/redeem")
    suspend fun redeemCoupon(
        @Body request: RedeemCouponRequest
    ): retrofit2.Response<ApiResponse<RedeemCouponResult>>

    @PUT("offers/{offerId}/relay-device")
    suspend fun updateOfferProcessingDevice(
        @Path("offerId") offerId: String,
        @Query("deviceId") deviceId: String?
    ): retrofit2.Response<ApiResponse<Unit>>

    @GET("devices/agent/me")
    suspend fun getMyDevices(): retrofit2.Response<ApiResponse<List<DeviceResponse>>>

    @POST("api/v1/devices/claim")
    suspend fun claimDevice(): retrofit2.Response<ApiResponse<DeviceDto>>

    @POST("api/v1/devices/{deviceId}/heartbeat")
    suspend fun renewDeviceLease(
        @Path("deviceId") deviceId: String,
    ): retrofit2.Response<ApiResponse<DeviceDto>>

    @PUT("api/v1/devices/{connectId}/token")
    suspend fun updateDeviceToken(
        @Path("connectId") connectId: String,
        @Body request: UpdateDeviceTokenRequest
    ): retrofit2.Response<ApiResponse<UpdateDeviceTokenResponse>>

    // Offers (Signature Offers)
    @GET("api/v1/offers")
    suspend fun getOffers(
        @Query("offset") offset: Int = 0,
        @Query("limit") limit: Int = 100,
        @Query("type") type: String? = null,
    ): retrofit2.Response<ApiResponse<List<ApiOfferVerificationInfo>>>

    // USSD success patterns (remote-configurable)
    @GET("api/v1/success-patterns")
    suspend fun getSuccessPatterns(): retrofit2.Response<ApiResponse<SuccessPatternConfigDto>>

    // Features
    @GET("features")
    suspend fun getAllFeatures(): retrofit2.Response<ApiResponse<List<FeatureResponse>>>

    @GET("features/code/{code}")
    suspend fun getFeatureByCode(
        @Path("code") code: String
    ): retrofit2.Response<ApiResponse<FeatureResponse>>

    @GET("feature-pass/feature/{featureId}")
    suspend fun getPassesForFeatureId(
        @Path("featureId") featureId: String
    ): retrofit2.Response<ApiResponse<List<FeaturePassResponse>>>


    // Messaging
    @POST("api/v1/messaging/token")
    suspend fun getCentrifugoConnectionToken(
        @Body request: MessagingTokenRequest,
    ): retrofit2.Response<CentrifugoConnectionTokenResponse>

    @POST("api/v1/messaging/device")
    suspend fun sendMessageToDevice(
        @Body request: FcmMessageRequest
    ): retrofit2.Response<ApiResponse<Unit>>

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

    @GET("api/v1/worker/me")
    suspend fun getWorkerProfile(
        @retrofit2.http.Header("X-Group-Id") groupId: String? = null,
    ): retrofit2.Response<ApiResponse<WorkerProfileDto>>

    @GET("api/v1/worker/offers")
    suspend fun getWorkerOffers(
        @retrofit2.http.Header("X-Group-Id") groupId: String? = null,
    ): retrofit2.Response<ApiResponse<List<ApiOfferVerificationInfo>>>

    @DELETE("api/v1/worker/groups/{groupId}")
    suspend fun leaveWorkerGroup(
        @Path("groupId") groupId: String,
        @retrofit2.http.Header("X-Group-Id") headerGroupId: String = groupId,
    ): retrofit2.Response<Unit>

    @POST("api/v1/worker/messaging/token")
    suspend fun getWorkerCentrifugoConnectionToken(
        @Body request: MessagingTokenRequest,
    ): retrofit2.Response<CentrifugoConnectionTokenResponse>
}
