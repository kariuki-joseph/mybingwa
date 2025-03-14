package com.example.bingwahybrid.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.bingwahybrid.data.local.entity.AccountHealthEntity

@Dao
interface AccountHealthDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(health: AccountHealthEntity)

    @Query("SELECT * FROM account_health WHERE id = 1 LIMIT 1")
    suspend fun getLastHealthCheck(): AccountHealthEntity?
}
