package com.example.bingwahybrid.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bingwahybrid.domain.sitelink.enums.SiteLinkAccountType

@Entity(
    tableName = "site_link"
)
data class SiteLinkEntity(
    @PrimaryKey val id: String,
    val siteName: String,
    val accountType: SiteLinkAccountType,
    val accountNumber: String,
    val siteLinkURL: String,
    @ColumnInfo(defaultValue = "0")
    val isActive: Boolean,
    val username: String? = null
)