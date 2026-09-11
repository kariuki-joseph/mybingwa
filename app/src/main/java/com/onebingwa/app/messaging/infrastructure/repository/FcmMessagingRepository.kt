package com.onebingwa.app.messaging.infrastructure.repository

import android.util.Log
import com.onebingwa.app.messaging.domain.model.DeviceMessage
import com.onebingwa.app.messaging.domain.repository.MessagingRepository
import javax.inject.Inject

private const val TAG = "FcmMessagingRepository"

/**
 * Legacy FCM device-to-device send path. OneBingwa uses Centrifugo for worker
 * messaging; `POST api/v1/messaging/device` is not on the backend.
 */
class FcmMessagingRepository @Inject constructor() : MessagingRepository {
    override suspend fun sendMessageToDevice(
        token: String,
        message: DeviceMessage,
    ) {
        Log.w(TAG, "sendMessageToDevice ignored (Centrifugo replaced FCM device messaging)")
    }
}
