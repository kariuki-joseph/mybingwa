package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.EnhancedAutoReply
import kotlinx.coroutines.flow.Flow

interface EnhancedAutoReplyRepository {
    suspend fun insertEnhancedAutoReply(enhancedAutoReply: EnhancedAutoReply): Long

    suspend fun insertAllEnhancedAutoReplies(enhancedAutoReplies: List<EnhancedAutoReply>): List<Long>

    suspend fun updateEnhancedAutoReply(enhancedAutoReply: EnhancedAutoReply)

    suspend fun deleteEnhancedAutoReply(enhancedAutoReply: EnhancedAutoReply)

    suspend fun deleteEnhancedAutoReplyById(id: Long)

    suspend fun getEnhancedAutoReplyById(id: Long): EnhancedAutoReply?

    fun getAllEnhancedAutoRepliesFlow(): Flow<List<EnhancedAutoReply>>

    suspend fun getAllEnhancedAutoReplies(): List<EnhancedAutoReply>

    suspend fun getAllActiveEnhancedAutoReplies(): List<EnhancedAutoReply>

    fun getAllActiveEnhancedAutoRepliesFlow(): Flow<List<EnhancedAutoReply>>

    suspend fun updateActiveStatus(id: Long, isActive: Boolean)
}
