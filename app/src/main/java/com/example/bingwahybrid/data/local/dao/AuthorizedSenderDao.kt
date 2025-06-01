package com.example.bingwahybrid.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.bingwahybrid.data.local.entity.AuthorizedSenderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AuthorizedSenderDao {
    @Insert
    suspend fun insert(sender: AuthorizedSenderEntity)

    @Query("SELECT * FROM authorized_senders WHERE sender = :sender LIMIT 1")
    suspend fun getSenderByPhoneNumber(sender: String): AuthorizedSenderEntity?

    @Query("SELECT * FROM authorized_senders")
    fun getAllAuthorizedSenders(): Flow<List<AuthorizedSenderEntity>>

    @Delete
    suspend fun delete(sender: AuthorizedSenderEntity)
    
    @Query("SELECT EXISTS(SELECT 1 FROM authorized_senders WHERE sender = :sender)")
    suspend fun isSenderAuthorized(sender: String): Boolean
}
