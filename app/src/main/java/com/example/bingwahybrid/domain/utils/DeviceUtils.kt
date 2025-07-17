package com.example.bingwahybrid.domain.utils

import android.os.Build

object DeviceUtils {
    fun getDeviceModel(): String = "${Build.MANUFACTURER} ${Build.MODEL}"
} 