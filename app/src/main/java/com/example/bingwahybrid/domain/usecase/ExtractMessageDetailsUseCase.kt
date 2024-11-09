package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.model.SmsMessage
import com.example.bingwahybrid.domain.services.interfaces.MessageExtractor
import javax.inject.Inject

class ExtractMessageDetailsUseCase @Inject constructor(
    private val messageExtractor: MessageExtractor
) {
    operator fun invoke(message: String): SmsMessage{
        return messageExtractor.extractDetails(message)
    }
}