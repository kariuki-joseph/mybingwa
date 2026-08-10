package com.onebingwa.app.data.settings.repository

import android.util.Log
import com.onebingwa.app.data.local.dao.AutoReplyDao
import com.onebingwa.app.data.features.mappers.toDomain
import com.onebingwa.app.data.devices.mappers.toDomain
import com.onebingwa.app.data.auth.mappers.toDomain
import com.onebingwa.app.data.auth.mappers.toEntity
import com.onebingwa.app.data.mappers.toDomain
import com.onebingwa.app.data.mappers.toEntity
import com.onebingwa.app.offers.infrastructure.mapper.toDomain
import com.onebingwa.app.offers.infrastructure.mapper.toEntity
import com.onebingwa.app.domain.enums.AutoReplyType
import com.onebingwa.app.domain.model.AutoReply
import com.onebingwa.app.domain.settings.repository.AutoReplyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private const val TAG = "AutoReplyRepositoryImpl"

class AutoReplyRepositoryImpl @Inject constructor(
    private val autoReplyDao: AutoReplyDao,
) : AutoReplyRepository {
    override suspend fun addAutoReply(autoReply: AutoReply) {
        try {
            return autoReplyDao.insertAutoReply(autoReply.toEntity())
        } catch (e: Exception) {
            Log.e(TAG, "addAutoReply: ", e)
            throw e
        }
    }

    override fun getAllAutoRepliesFlow(): Flow<List<AutoReply>> {
        return autoReplyDao.getAutoRepliesFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getAutoReplies(): List<AutoReply> {
        try {
            return autoReplyDao.getAutoReplies().map { it.toDomain() }
        } catch (e: Exception) {
            Log.e(TAG, "getAutoReplies: ", e)
            throw e
        }
    }

    override suspend fun getAutoReplyById(id: Long): AutoReply? {
        try {
            return autoReplyDao.getById(id)?.toDomain()
        } catch (e: Exception) {
            Log.e(TAG, "getAutoReplyById: ", e)
            throw e
        }
    }

    override suspend fun getAutoReplyByType(autoReplyType: AutoReplyType): AutoReply? {
        try {
            return autoReplyDao.getByType(autoReplyType.name)?.toDomain()
        } catch (e: Exception) {
            Log.d(TAG, "getAutoReply", e)
            throw e
        }
    }

    override suspend fun updateAutoReply(autoReply: AutoReply) {
        try {
            autoReplyDao.updateAutoReply(
                id = autoReply.id,
                title = autoReply.title,
                message = autoReply.message,
                type = autoReply.type.name,
                isActive = autoReply.isActive,
                amount = autoReply.amount
            )
        } catch (e: Exception) {
            Log.e(TAG, "updateAutoReply: ", e)
            throw e
        }
    }

    override suspend fun activateAutoReply(autoReplyType: AutoReplyType) {
        try {
            autoReplyDao.activateAutoReply(autoReplyType.name)
        } catch (e: Exception) {
            Log.e(TAG, "activateAutoReply: ", e)
            throw e
        }
    }

    override suspend fun deactivateAutoReply(autoReplyType: AutoReplyType) {
        try {
            autoReplyDao.deactivateAutoReply(autoReplyType.name)
        } catch (e: Exception) {
            Log.e(TAG, "deactivateAutoReply: ", e)
            throw e
        }
    }

    override suspend fun deleteAutoReply(id: Long): Boolean {
        try {
            val rowsDeleted = autoReplyDao.deleteById(id)
            return rowsDeleted > 0
        } catch (e: Exception) {
            Log.e(TAG, "deleteAutoReply: ", e)
            throw e
        }
    }
}
