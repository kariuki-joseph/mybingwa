package com.example.bingwahybrid.data.offers.response

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class ApiOfferVerificationInfo(
    val id: String,
    val name: String,
    val ussdCode: String,
    val type: String,
    val price: Int,
    val code: String,
    val version: Int,
    val maxPagination: Int,
    val steps: List<ApiVerifiedOfferStep>
)