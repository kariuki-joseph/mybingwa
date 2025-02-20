package com.example.bingwahybrid.data.remote.api.response

data class LatestAppVersionResponse(
    val versionCode: String,
    val apkUrl: String,
    val changelog: String,
    val isMandatory: Boolean
)