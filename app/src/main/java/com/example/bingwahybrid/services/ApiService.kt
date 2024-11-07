package com.example.bingwahybrid.services

import com.example.bingwahybrid.data.models.api.request.SignUpRequest
import com.example.bingwahybrid.data.models.api.request.StkRequest
import com.example.bingwahybrid.data.models.api.request.VerifyOtpRequest
import com.example.bingwahybrid.data.models.api.response.SignUpResponse
import com.example.bingwahybrid.data.models.api.response.StkResponse
import com.example.bingwahybrid.data.models.api.response.VerifyOtpResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("signup")
    suspend fun signUp(
        @Body request: SignUpRequest,
    ): retrofit2.Response<SignUpResponse>


    @POST("verify")
    suspend fun verifyOtp(
        @Body request: VerifyOtpRequest,
    ): retrofit2.Response<VerifyOtpResponse>

    @POST("stk")
    suspend fun sendStkPush(
        @Body stkRequest: StkRequest,
    ): retrofit2.Response<StkResponse>
}
