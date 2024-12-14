package com.example.bingwahybrid.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bingwahybrid.domain.model.SiteLinkAccountType
import java.util.UUID

@Entity(
    tableName = "site_link"
)
data class SiteLinkEntity(
    @PrimaryKey val id: String,
    val siteName: String,
    val accountType: SiteLinkAccountType,
    val accountNumber: String,
    val siteLinkURL: String,
)
