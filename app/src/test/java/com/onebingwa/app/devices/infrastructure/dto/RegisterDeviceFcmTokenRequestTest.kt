package com.onebingwa.app.devices.infrastructure.dto

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class RegisterDeviceFcmTokenRequestTest {

    @Test
    fun `gson writes snake_case fcm_token`() {
        val json = Gson().toJson(RegisterDeviceFcmTokenRequest("tok-abc"))

        assertEquals("""{"fcm_token":"tok-abc"}""", json)
        assertFalse(json.contains("fcmToken"))
    }
}
