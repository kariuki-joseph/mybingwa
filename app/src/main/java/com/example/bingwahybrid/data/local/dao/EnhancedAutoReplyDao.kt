package com.example.bingwahybrid.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.bingwahybrid.data.local.entity.EnhancedAutoReplyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EnhancedAutoReplyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(enhancedAutoReply: EnhancedAutoReplyEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(enhancedAutoReplies: List<EnhancedAutoReplyEntity>): List<Long>

    @Update
    suspend fun update(enhancedAutoReply: EnhancedAutoReplyEntity)

    @Delete
    suspend fun delete(enhancedAutoReply: EnhancedAutoReplyEntity)

    @Query("DELETE FROM enhanced_auto_replies WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM enhanced_auto_replies WHERE id = :id")
    suspend fun getById(id: Long): EnhancedAutoReplyEntity?

    @Query("SELECT * FROM enhanced_auto_replies")
    fun getAllFlow(): Flow<List<EnhancedAutoReplyEntity>>

    @Query("SELECT * FROM enhanced_auto_replies")
    suspend fun getAll(): List<EnhancedAutoReplyEntity>

    @Query("SELECT * FROM enhanced_auto_replies WHERE isActive = 1")
    suspend fun getAllActive(): List<EnhancedAutoReplyEntity>

    @Query("SELECT * FROM enhanced_auto_replies WHERE isActive = 1")
    fun getAllActiveFlow(): Flow<List<EnhancedAutoReplyEntity>>

    @Query("UPDATE enhanced_auto_replies SET isActive = :isActive WHERE id = :id")
    suspend fun updateActiveStatus(id: Long, isActive: Boolean)
}
