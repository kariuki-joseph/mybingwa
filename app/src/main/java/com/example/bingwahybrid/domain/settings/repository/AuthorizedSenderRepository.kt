package com.example.bingwahybrid.domain.settings.repository

import com.example.bingwahybrid.domain.sms.model.AuthorizedSender
import kotlinx.coroutines.flow.Flow

interface AuthorizedSenderRepository {
    val authorizedSenders: Flow<List<AuthorizedSender>>
    
    suspend fun addAuthorizedSender(sender: AuthorizedSender)
    
    suspend fun deleteSender(sender: AuthorizedSender)
    
    suspend fun isSenderAuthorized(sender: String): Boolean
}
