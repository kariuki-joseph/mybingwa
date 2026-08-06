package com.onebingwa.app.data.remote.api.response

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class LatestAppVersionResponse(
    val versionCode: String,
    val apkUrl: String,
    val changelog: String,
    val isMandatory: Boolean
)