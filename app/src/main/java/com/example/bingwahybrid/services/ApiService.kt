package com.example.bingwahybrid.services

import com.example.bingwahybrid.data.models.StkRequest
import com.example.bingwahybrid.data.models.StkResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("stk")
    suspend fun sendStkPush(
        @Body stkRequest: StkRequest
    ): retrofit2.Response<StkResponse>

    @POST("/verify")
    suspend fun verifyOtp(
        @Body otp: String
    ): retrofit2.Response<Unit>
}
