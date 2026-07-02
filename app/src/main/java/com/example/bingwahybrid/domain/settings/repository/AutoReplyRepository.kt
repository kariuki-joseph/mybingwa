package com.example.bingwahybrid.domain.settings.repository

import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.model.AutoReply
import kotlinx.coroutines.flow.Flow

interface AutoReplyRepository {
    suspend fun addAutoReply(autoReply: AutoReply)
    suspend fun getAutoReplies(): List<AutoReply>
    fun getAllAutoRepliesFlow(): Flow<List<AutoReply>>
    suspend fun getAutoReplyByType(autoReplyType: AutoReplyType): AutoReply?
    suspend fun getAutoReplyById(id: Long): AutoReply?
    suspend fun updateAutoReply(autoReply: AutoReply)
    suspend fun activateAutoReply(autoReplyType: AutoReplyType)
    suspend fun deactivateAutoReply(autoReplyType: AutoReplyType)
    suspend fun deleteAutoReply(id: Long): Boolean
}

