package com.example.bingwahybrid.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.bingwahybrid.data.model.Pref

@Entity(
    tableName = "preferences",
    indices = [Index(value = ["key"])]
)
data class PrefEntity(
    @PrimaryKey override val key: String,
    override val value: String,
) : Pref