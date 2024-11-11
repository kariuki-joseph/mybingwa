package com.example.bingwahybrid.data.repository

import android.util.Log
import androidx.compose.runtime.referentialEqualityPolicy
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.data.remote.api.request.SiteLinkRequest
import com.example.bingwahybrid.domain.model.SiteLink
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.repository.SiteLinkRepository

private const val TAG = "SiteLinkRepositoryImpl"

class SiteLinkRepositoryImpl(
    private val prefsRepository: PrefsRepository,
    private val apiService: ApiService,
) : SiteLinkRepository {
    override suspend fun getSiteLink(): SiteLink? {
        val url = prefsRepository.getSiteLinkUrl()
        if (url.isEmpty()) return null
        val name = prefsRepository.getSiteLinkName()
        val phone = prefsRepository.getSiteLinkPhone()
        val till = prefsRepository.getSiteLinkTill()
        return SiteLink(name, url, phoneNumber = phone, tillNumber = till)
    }

    override suspend fun requestSiteLink(name: String, phone: String, till: String) {
        val siteLinkRequest = SiteLinkRequest(
            sitename = name,
            till = till,
            mpesaNumber = phone
        )
        try {
            val response = apiService.requestSiteLink(siteLinkRequest)
            if (!response.isSuccessful) {
                throw Exception("Unknown error requesting siteLink")
            }
            if (response.body() != null || !response.body()?.success!!) {
                throw Exception(response.body()?.message ?: "Unknown error")
            }

            response.body()?.data?.let { site ->
                prefsRepository.setSiteLinkUrl(site.siteLinkUrl)
                prefsRepository.setSiteLinkName(site.siteName)
                prefsRepository.setSiteLinkPhone(phone)
                prefsRepository.setSiteLinkTill(till)
            }
        } catch (e: Exception) {
            Log.e(TAG, e.toString())
            throw e
        }
    }

    override suspend fun updateSiteLink(name: String, phone: String, till: String) {
        try {
            prefsRepository.setSiteLinkName(name)
            prefsRepository.setSiteLinkPhone(phone)
            prefsRepository.setSiteLinkTill(till)
        } catch (e: Exception) {
            throw e
        }
    }

}