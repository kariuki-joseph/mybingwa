package com.onebingwa.app.security.domain

interface DeviceIdProvider {
    fun getDeviceId(): String
}