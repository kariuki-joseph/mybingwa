package com.example.bingwahybrid.data.remote.api

import com.example.bingwahybrid.data.remote.api.request.SignUpRequest
import com.example.bingwahybrid.data.remote.api.request.StkRequest
import com.example.bingwahybrid.data.remote.api.request.VerifyOtpRequest
import com.example.bingwahybrid.data.remote.api.response.ApiResponse
import com.example.bingwahybrid.data.remote.api.response.CommissionRateResponse
import com.example.bingwahybrid.data.remote.api.response.SignUpResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @POST("signup")
    suspend fun signUp(
        @Body request: SignUpRequest,
    ): retrofit2.Response<SignUpResponse>


    @POST("verify")
    suspend fun verifyOtp(
        @Body request: VerifyOtpRequest,
    ): retrofit2.Response<ApiResponse<Unit>>

    @POST("stk")
    suspend fun sendStkPush(
        @Body stkRequest: StkRequest,
    ): retrofit2.Response<ApiResponse<Unit>>

    @GET("rates")
    suspend fun getCommissionRates(): retrofit2.Response<ApiResponse<List<CommissionRateResponse>>>
}
