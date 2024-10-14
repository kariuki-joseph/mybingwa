package com.example.bingwahybrid.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bingwahybrid.data.enums.PrefKey

@Entity(tableName = "settings")
data class PrefsEntity(
    @PrimaryKey override val key: PrefKey,
    override val value: String
): Pref