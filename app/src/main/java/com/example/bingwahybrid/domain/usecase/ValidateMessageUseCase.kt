package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.services.interfaces.MessageValidator
import javax.inject.Inject

class ValidateMessageUseCase @Inject constructor(
    private val messageValidator: MessageValidator
) {
    suspend operator fun invoke(sender: String, subscriptionId: Int, message: String){
        messageValidator.validate(sender, subscriptionId, message)
    }
}