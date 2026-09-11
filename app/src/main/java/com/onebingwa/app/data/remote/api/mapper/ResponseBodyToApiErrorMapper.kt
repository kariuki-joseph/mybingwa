package com.onebingwa.app.data.remote.api.mapper

import com.onebingwa.app.data.remote.api.response.ApiError
import com.google.gson.Gson
import okhttp3.ResponseBody

fun ResponseBody?.toApiError(): ApiError? {
    return try {
        Gson().fromJson(this?.string(), ApiError::class.java)
    } catch (e: Exception) {
        null
    }
}