package com.example.bingwahybrid.data.messaging.repository

import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.messaging.requests.DestinationDto
import com.example.bingwahybrid.data.messaging.requests.FcmMessageRequest
import com.example.bingwahybrid.data.messaging.requests.MessagePayloadDto
import com.example.bingwahybrid.data.messaging.requests.SourceDto
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.messaging.model.DeviceMessage
import com.example.bingwahybrid.domain.messaging.repository.MessagingRepository
import javax.inject.Inject

class FcmMessagingRepository @Inject constructor(
    val apiService: ApiService
) : MessagingRepository {
    override suspend fun sendMessageToDevice(
        token: String,
        message: DeviceMessage
    ) {

        val request = FcmMessageRequest(
            token = token,
            message = MessagePayloadDto(
                event = message.event,
                source = SourceDto(
                    connectId = message.source.connectId,
                    deviceId = message.source.deviceId
                ),
                destination = DestinationDto(
                    deviceId = message.destination.deviceId
                ),
                payload = message.payload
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