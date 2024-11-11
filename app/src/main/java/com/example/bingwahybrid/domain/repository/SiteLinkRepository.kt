package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.SiteLink

interface SiteLinkRepository {
    suspend fun getSiteLink(): SiteLink?
    suspend fun requestSiteLink(name: String, phone: String, till: String)
    suspend fun updateSiteLink(name: String, phone: String, till: String)
}