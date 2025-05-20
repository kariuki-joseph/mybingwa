package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.local.dao.EnhancedAutoReplyDao
import com.example.bingwahybrid.data.local.entity.EnhancedAutoReplyEntity
import com.example.bingwahybrid.domain.model.EnhancedAutoReply
import com.example.bingwahybrid.domain.repository.EnhancedAutoReplyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class EnhancedAutoReplyRepositoryImpl @Inject constructor(
    private val enhancedAutoReplyDao: EnhancedAutoReplyDao
) : EnhancedAutoReplyRepository {

    override suspend fun insertEnhancedAutoReply(enhancedAutoReply: EnhancedAutoReply): Long {
        return enhancedAutoReplyDao.insert(enhancedAutoReply.toEntity())
    }

    override suspend fun insertAllEnhancedAutoReplies(enhancedAutoReplies: List<EnhancedAutoReply>): List<Long> {
        return enhancedAutoReplyDao.insertAll(enhancedAutoReplies.map { it.toEntity() })
    }

    override suspend fun updateEnhancedAutoReply(enhancedAutoReply: EnhancedAutoReply) {
        enhancedAutoReplyDao.update(enhancedAutoReply.toEntity())
    }

    override suspend fun deleteEnhancedAutoReply(enhancedAutoReply: EnhancedAutoReply) {
        enhancedAutoReplyDao.delete(enhancedAutoReply.toEntity())
    }

    override suspend fun deleteEnhancedAutoReplyById(id: Long) {
        enhancedAutoReplyDao.deleteById(id)
    }

    override suspend fun getEnhancedAutoReplyById(id: Long): EnhancedAutoReply? {
        return enhancedAutoReplyDao.getById(id)?.toDomain()
    }

    override fun getAllEnhancedAutoRepliesFlow(): Flow<List<EnhancedAutoReply>> {
        return enhancedAutoReplyDao.getAllFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getAllEnhancedAutoReplies(): List<EnhancedAutoReply> {
        return enhancedAutoReplyDao.getAll().map { it.toDomain() }
    }

    override suspend fun getAllActiveEnhancedAutoReplies(): List<EnhancedAutoReply> {
        return enhancedAutoReplyDao.getAllActive().map { it.toDomain() }
    }

    override fun getAllActiveEnhancedAutoRepliesFlow(): Flow<List<EnhancedAutoReply>> {
        return enhancedAutoReplyDao.getAllActiveFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun updateActiveStatus(id: Long, isActive: Boolean) {
        enhancedAutoReplyDao.updateActiveStatus(id, isActive)
    }

    // Extension functions for mapping between domain and entity
    private fun EnhancedAutoReply.toEntity(): EnhancedAutoReplyEntity {
        return EnhancedAutoReplyEntity(
            id = id,
            title = title,
            message = message,
            isActive = isActive
        )
    }

    private fun EnhancedAutoReplyEntity.toDomain(): EnhancedAutoReply {
        return EnhancedAutoReply(
            id = id,
            title = title,
            message = message,
            isActive = isActive
        )
    }
}
