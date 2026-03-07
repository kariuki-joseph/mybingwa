package com.example.bingwahybrid.data.remote.api

import com.example.bingwahybrid.data.auth.requests.RefreshAccessTokenRequest
import com.example.bingwahybrid.data.devices.response.DeviceResponse
import com.example.bingwahybrid.data.features.response.FeaturePassResponse
import com.example.bingwahybrid.data.features.response.FeatureResponse
import com.example.bingwahybrid.data.offers.request.SyncOfferRequest
import com.example.bingwahybrid.data.offers.response.ApiOffer
import com.example.bingwahybrid.data.offers.response.ApiOfferVerificationInfo
import com.example.bingwahybrid.data.remote.api.request.AccountHealthRequest
import com.example.bingwahybrid.data.remote.api.request.AddRemoteOfferRequest
import com.example.bingwahybrid.data.auth.requests.ResendOtpRequest
import com.example.bingwahybrid.data.auth.requests.SignInRequest
import com.example.bingwahybrid.data.auth.requests.SignUpRequest
import com.example.bingwahybrid.data.sitelink.requests.CreateSiteLinkRequest
import com.example.bingwahybrid.data.remote.api.request.StkRequest
import com.example.bingwahybrid.data.subscriptions.requests.SubscriptionRequest
import com.example.bingwahybrid.data.auth.requests.UpdateProfileRequest
import com.example.bingwahybrid.data.sitelink.requests.UpdateSiteLinkOfferRequest
import com.example.bingwahybrid.data.sitelink.requests.UpdateSiteLinkRequest
import com.example.bingwahybrid.data.auth.requests.VerifyOtpRequest
import com.example.bingwahybrid.data.remote.api.request.RedeemCouponRequest
import com.example.bingwahybrid.data.remote.api.response.RedeemCouponResult
import com.example.bingwahybrid.data.remote.api.response.AccountHealthResponse
import com.example.bingwahybrid.data.remote.api.response.AdminPhoneResponse
import com.example.bingwahybrid.data.auth.response.ApiAgent
import com.example.bingwahybrid.data.remote.api.response.ApiResponse
import com.example.bingwahybrid.data.remote.api.response.CommissionRateResponse
import com.example.bingwahybrid.data.remote.api.response.HybridConnectResponse
import com.example.bingwahybrid.data.remote.api.response.LatestAppVersionResponse
import com.example.bingwahybrid.data.remote.api.response.ResendOtpResponse
import com.example.bingwahybrid.data.auth.response.SignInResponse
import com.example.bingwahybrid.data.auth.response.SignUpResponse
import com.example.bingwahybrid.data.sitelink.response.SiteLinkDetailsResponse
import com.example.bingwahybrid.data.sitelink.response.SiteLinkResponse
import com.example.bingwahybrid.data.remote.api.response.SubscriptionPackageResponse
import com.example.bingwahybrid.data.subscriptions.response.SignedSubscriptionResponse
import com.example.bingwahybrid.data.auth.requests.UpdatePinRequest
import com.example.bingwahybrid.data.devices.requests.UpdateDeviceTokenRequest
import com.example.bingwahybrid.data.devices.response.UpdateDeviceTokenResponse
import com.example.bingwahybrid.data.messaging.requests.FcmMessageRequest
import com.example.bingwahybrid.data.offers.request.OfferChannelDto
import com.example.bingwahybrid.data.sitelink.response.UsernameAvailabilityResponse
import com.example.bingwahybrid.data.subscriptions.requests.SignExistingSubscriptionRequest
import com.example.bingwahybrid.domain.auth.models.AuthToken
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("signup")
    suspend fun signUp(
        @Body request: SignUpRequest,
    ): retrofit2.Response<ApiResponse<SignUpResponse>>

    @POST("signin")
    suspend fun signIn(
        @Body request: SignInRequest,
    ): retrofit2.Response<ApiResponse<SignInResponse>>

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

    @POST("auth/token")
    suspend fun refreshAccessToken(
        @Body request: RefreshAccessTokenRequest
    ): retrofit2.Response<ApiResponse<AuthToken>>

    @GET("me")
    suspend fun getMyProfile(): retrofit2.Response<ApiResponse<ApiAgent>>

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

    @PUT("api/v1/devices/{connectId}/token")
    suspend fun updateDeviceToken(
        @Path("connectId") connectId: String,
        @Body request: UpdateDeviceTokenRequest
    ): retrofit2.Response<ApiResponse<UpdateDeviceTokenResponse>>

    // Verified Offers
    @GET("api/v1/offers/verified")
    suspend fun getVerifiedOffers(): retrofit2.Response<ApiResponse<List<ApiOfferVerificationInfo>>>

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
    @POST("api/v1/messaging/device")
    suspend fun sendMessageToDevice(
        @Body request: FcmMessageRequest
    ): retrofit2.Response<ApiResponse<Unit>>
}
