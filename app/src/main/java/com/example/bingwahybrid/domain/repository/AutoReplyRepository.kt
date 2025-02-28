package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.model.AutoReply

interface AutoReplyRepository {
    suspend fun addAutoReply(autoReply: AutoReply)
    suspend fun getAutoReplies(): List<AutoReply>
    suspend fun getAutoReplyByType(autoReplyType: AutoReplyType): AutoReply?
    suspend fun updateAutoReply(autoReply: AutoReply)
    suspend fun activateAutoReply(autoReplyType: AutoReplyType)
    suspend fun deactivateAutoReply(autoReplyType: AutoReplyType)
}