package com.example.bingwahybrid.data.models

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "preferences",
    indices = [Index(value = ["key"])]
)
data class PrefEntity(
    @PrimaryKey override val key: String,
    override val value: String,
) : Pref