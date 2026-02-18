package com.example.bingwahybrid.data.remote.api.response

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class LatestAppVersionResponse(
    val versionCode: String,
    val apkUrl: String,
    val changelog: String,
    val isMandatory: Boolean
)