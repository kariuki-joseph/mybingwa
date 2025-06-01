package com.example.bingwahybrid.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.bingwahybrid.data.local.entity.EnhancedAutoReplyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AutoReplyDao {
    @Insert
    suspend fun insertAutoReply(autoReply: EnhancedAutoReplyEntity)

    @Query("UPDATE enhanced_auto_replies SET title = :title, message = :message, type = :type, isActive = :isActive, amount = :amount WHERE id = :id")
    suspend fun updateAutoReply(
        id: Long,
        title: String,
        message: String,
        type: String,
        isActive: Boolean,
        amount: Int?,
    )

    @Query("SELECT * FROM enhanced_auto_replies")
    suspend fun getAutoReplies(): List<EnhancedAutoReplyEntity>

    @Query("SELECT * FROM enhanced_auto_replies")
    fun getAutoRepliesFlow(): Flow<List<EnhancedAutoReplyEntity>>

    @Query("SELECT * FROM enhanced_auto_replies WHERE type = :autoReplyType")
    suspend fun getByType(autoReplyType: String): EnhancedAutoReplyEntity?

    @Query("SELECT * FROM enhanced_auto_replies WHERE id = :id")
    suspend fun getById(id: Long): EnhancedAutoReplyEntity?

    @Query("UPDATE enhanced_auto_replies SET isActive = 1 WHERE type = :type")
    suspend fun activateAutoReply(type: String)

    @Query("UPDATE enhanced_auto_replies SET isActive = 0 WHERE type = :type")
    suspend fun deactivateAutoReply(type: String)

    @Query("UPDATE enhanced_auto_replies SET isActive = :isActive WHERE id = :id")
    suspend fun updateActiveStatus(id: Long, isActive: Boolean)

    @Query("DELETE FROM enhanced_auto_replies WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}
