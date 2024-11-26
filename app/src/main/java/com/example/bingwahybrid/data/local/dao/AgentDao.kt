package com.example.bingwahybrid.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.bingwahybrid.data.local.entity.AgentEntity
import java.util.UUID

@Dao
interface AgentDao {
    @Insert
    suspend fun createAgent(agent: AgentEntity)

    @Query("SELECT * FROM agents WHERE id = :agentId")
    suspend fun getAgent(agentId: UUID): AgentEntity?

    @Query("UPDATE agents SET firstName = :firstName WHERE id = :agentId")
    suspend fun updateAgentFirstName(agentId: UUID, firstName: String)

    @Query("UPDATE agents SET lastName = :lastName WHERE id = :agentId")
    suspend fun updateAgentLastName(agentId: UUID, lastName: String)

    @Query("UPDATE agents SET phoneNumber = :phoneNumber WHERE id = :agentId")
    suspend fun updateAgentPhoneNumber(agentId: UUID, phoneNumber: String)

    @Query("UPDATE agents SET email = :email WHERE id = :agentId")
    suspend fun updateAgentEmail(agentId: UUID, email: String)

    @Query("UPDATE agents SET pin = :pin WHERE id = :agentId")
    suspend fun updateAgentPin(agentId: UUID, pin: String)

    @Delete
    suspend fun deleteAgent(agent: AgentEntity)
}