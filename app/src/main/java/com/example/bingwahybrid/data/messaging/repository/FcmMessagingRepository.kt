package com.example.bingwahybrid.data.messaging.repository

import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.messaging.requests.DestinationDto
import com.example.bingwahybrid.data.messaging.requests.FcmMessageRequest
import com.example.bingwahybrid.data.messaging.requests.MessagePayloadDto
import com.example.bingwahybrid.data.messaging.requests.SourceDto
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.messaging.model.RemoteMessage
import com.example.bingwahybrid.domain.messaging.repository.MessagingRepository
import javax.inject.Inject

class FcmMessagingRepository @Inject constructor(
    val apiService: ApiService
) : MessagingRepository {
    override suspend fun sendMessageToDevice(
        token: String,
        payload: RemoteMessage
    ) {

        val request = FcmMessageRequest(
            token = token,
            payload = MessagePayloadDto(
                source = SourceDto(
                    connectId = payload.source.connectId,
                    deviceId = payload.source.deviceId
                ),
                destination = DestinationDto(
                    deviceId = payload.destination.deviceId
                ),
                payload = payload.payload
            )
        )

        val response = apiService.sendMessageToDevice(request)

        if (!response.isSuccessful) {
            val errorMessage =
                response.errorBody()?.toApiError()?.message ?: "Unknown error sending your message"
            throw Exception(errorMessage)
        }
    }
}