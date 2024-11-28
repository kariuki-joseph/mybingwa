package com.example.bingwahybrid.data.repository

import android.util.Log
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.data.remote.api.request.SiteLinkRequest
import com.example.bingwahybrid.domain.model.SiteLink
import com.example.bingwahybrid.domain.model.SiteLinkAccountType
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.repository.SiteLinkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "SiteLinkRepositoryImpl"

class SiteLinkRepositoryImpl(
    private val prefsRepository: PrefsRepository,
    private val apiService: ApiService,
) : SiteLinkRepository {
    private val _siteLink = MutableStateFlow<SiteLink?>(null)
    override val siteLink: StateFlow<SiteLink?> = _siteLink.asStateFlow()

    override suspend fun getSiteLink() {
        val url = prefsRepository.getSiteLinkUrl()
        if (url.isEmpty()) return
        val siteName = prefsRepository.getSiteLinkName()
        val accountNumber = prefsRepository.getSiteLinkAccountNumber()
        val accountType = prefsRepository.getSiteLinkAccountType()
        _siteLink.value = SiteLink(
            name = siteName,
            url = url,
            accountType = accountType,
            accountNumber = accountNumber
        )
    }

    override suspend fun requestSiteLink(
        siteName: String,
        accountNumber: String,
        accountType: SiteLinkAccountType,
    ) {
        val siteLinkRequest = SiteLinkRequest(
            siteName = siteName,
            accountNumber = accountNumber,
            accountType = accountType
        )
        try {
            val response = apiService.requestSiteLink(siteLinkRequest)
            if (!response.isSuccessful) {
                val errorCode = response.code()
                Log.e(TAG, "Error code: $errorCode, Error message: ${response.errorBody()}")
                throw Exception(
                    response.errorBody()?.toApiError()?.message ?: "Error generating SiteLink"
                )
            }
            if (response.body() != null || !response.body()?.success!!) {
                throw Exception(response.body()?.msg ?: "Unknown error")
            }

            response.body()?.data?.let { site ->
                prefsRepository.setSiteLinkUrl(site.siteLinkUrl)
                prefsRepository.setSiteLinkName(site.siteName)
                prefsRepository.setSiteLinkAccountNumber(accountNumber)
                prefsRepository.setSiteLinkAccountType(accountType)

                _siteLink.value = SiteLink(
                    name = site.siteName,
                    url = site.siteLinkUrl,
                    accountNumber = accountNumber,
                    accountType = accountType
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, e.toString())
            throw e
        }
    }

    override suspend fun updateSiteLink(
        siteName: String,
        accountNumber: String,
        accountType: SiteLinkAccountType,
    ) {
        try {
            prefsRepository.setSiteLinkName(siteName)
            prefsRepository.setSiteLinkAccountNumber(accountNumber)
            prefsRepository.setSiteLinkAccountType(accountType)
        } catch (e: Exception) {
            throw e
        }
    }

}