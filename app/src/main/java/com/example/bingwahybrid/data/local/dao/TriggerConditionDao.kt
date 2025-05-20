package com.example.bingwahybrid.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.bingwahybrid.data.local.entity.TriggerConditionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TriggerConditionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(triggerCondition: TriggerConditionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(triggerConditions: List<TriggerConditionEntity>): List<Long>

    @Update
    suspend fun update(triggerCondition: TriggerConditionEntity)

    @Delete
    suspend fun delete(triggerCondition: TriggerConditionEntity)

    @Query("DELETE FROM trigger_conditions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM trigger_conditions WHERE id = :id")
    suspend fun getById(id: Long): TriggerConditionEntity?

    @Query("SELECT * FROM trigger_conditions")
    fun getAllFlow(): Flow<List<TriggerConditionEntity>>

    @Query("SELECT * FROM trigger_conditions")
    suspend fun getAll(): List<TriggerConditionEntity>

    @Query("SELECT * FROM trigger_conditions WHERE autoReplyId = :autoReplyId")
    suspend fun getAllByAutoReplyId(autoReplyId: Long): List<TriggerConditionEntity>

    @Query("SELECT * FROM trigger_conditions WHERE type = :type")
    suspend fun getAllByType(type: String): List<TriggerConditionEntity>

    @Query("SELECT * FROM trigger_conditions WHERE type = :type AND value LIKE :valuePattern")
    suspend fun getByTypeAndValuePattern(type: String, valuePattern: String): List<TriggerConditionEntity>
}
