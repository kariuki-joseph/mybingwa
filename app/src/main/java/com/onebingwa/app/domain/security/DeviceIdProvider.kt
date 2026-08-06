package com.onebingwa.app.domain.security

interface DeviceIdProvider {
    fun getDeviceId(): String
}