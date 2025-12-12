package com.example.bingwahybrid.data.sitelink.repository

import android.util.Log
import com.example.bingwahybrid.data.local.dao.SiteLinkDao
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.features.mappers.toDomain
import com.example.bingwahybrid.data.devices.mappers.toDomain
import com.example.bingwahybrid.data.auth.mappers.toDomain
import com.example.bingwahybrid.data.auth.mappers.toEntity
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.data.remote.api.request.AddSiteLinkOfferRequest
import com.example.bingwahybrid.data.remote.api.request.UpdateSiteLinkRequest
import com.example.bingwahybrid.data.sitelink.requests.CreateSiteLinkRequest
import com.example.bingwahybrid.data.sitelink.requests.UpdateSiteLinkOfferRequest
import com.example.bingwahybrid.domain.devices.model.Device
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.sitelink.enums.SiteLinkAccountType
import com.example.bingwahybrid.domain.sitelink.model.SiteLink
import com.example.bingwahybrid.domain.sitelink.repository.SiteLinkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

private const val TAG = "SiteLinkRepositoryImpl"

class SiteLinkRepositoryImpl(
    private val siteLinkDao: SiteLinkDao,
    private val apiService: ApiService,
) : SiteLinkRepository {
    private val _siteLink = MutableStateFlow<SiteLink?>(null)
    override val siteLink: StateFlow<SiteLink?> = _siteLink.asStateFlow()

    override suspend fun getSavedSiteLink(): SiteLink? {
        val siteLink = siteLinkDao.getSiteLink()
        siteLink?.let {
            _siteLink.value = it.toDomain()
        }
        return siteLink?.toDomain()
    }

    override suspend fun updateSiteLinkLocal(siteLink: SiteLink) {
        try {
            val existingSiteLink = siteLinkDao.getSiteLink()
            if (existingSiteLink == null) {
                siteLinkDao.insert(siteLink.toEntity())
            } else {
                siteLinkDao.update(siteLink.toEntity())
            }
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun activateSiteLink(siteLink: SiteLink) {
        try {
            val response = apiService.activateSiteLink(siteLink.id)
            if (!response.isSuccessful) {
                val errorCode = response.code()
                Log.e(TAG, "Error code: $errorCode, Error message: ${response.errorBody()}")
                throw Exception(
                    response.errorBody()?.toApiError()?.message ?: "Error activating SiteLink"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun deactivateSiteLink(siteLink: SiteLink) {
        try {
            val response = apiService.deactivateSiteLink(siteLink.id)
            if (!response.isSuccessful) {
                val errorCode = response.code()
                Log.e(TAG, "Error code: $errorCode, Error message: ${response.errorBody()}")
                throw Exception(
                    response.errorBody()?.toApiError()?.message ?: "Error deactivating SiteLink"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun createSiteLink(
        siteName: String,
        accountNumber: String,
        accountType: SiteLinkAccountType,
        username: String,
    ) {
        val createSiteLinkRequest = CreateSiteLinkRequest(
            siteName = siteName,
            accountNumber = accountNumber,
            accountType = accountType,
            username = username
        )
        try {
            val response = apiService.createSiteLink(createSiteLinkRequest)
            if (!response.isSuccessful) {
                val errorCode = response.code()
                Log.e(TAG, "Error code: $errorCode, Error message: ${response.errorBody()}")
                throw Exception(
                    response.errorBody()?.toApiError()?.message ?: "Error generating SiteLink"
                )
            }

            response.body()?.data?.let { site ->
                val siteLink = site.toDomain()
                siteLinkDao.insert(siteLink.toEntity())
                _siteLink.value = siteLink
            }
        } catch (e: Exception) {
            Log.e(TAG, e.toString())
            throw e
        }
    }

    override suspend fun updateSiteLinkRemote(siteLink: SiteLink) {
        try {
            val updateRequest = UpdateSiteLinkRequest(
                siteLinkId = siteLink.id,
                siteName = siteLink.siteName,
                accountType = siteLink.accountType.name,
                accountNumber = siteLink.accountNumber,
                username = siteLink.username
            )

            val response = apiService.updateSiteLink(siteLink.id, updateRequest)

            if (!response.isSuccessful) {
                val errorCode = response.code()
                Log.e(TAG, "Error code: $errorCode, Error message: ${response.errorBody()}")
                throw Exception(
                    response.errorBody()?.toApiError()?.message ?: "Error updating SiteLink"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, e.toString())
            throw e
        }
    }


    override suspend fun deleteSiteLinkRemote(siteLink: SiteLink) {
        try {
            val response = apiService.deleteSiteLink(siteLink.id)
            if (!response.isSuccessful) {
                val errorCode = response.code()
                Log.e(TAG, "Error code: $errorCode, Error message: ${response.errorBody()}")
                throw Exception(
                    response.errorBody()?.toApiError()?.message
                        ?: "Error deleting SiteLink from API"
                )
            }
            _siteLink.value = null
        } catch (e: Exception) {
            Log.e(TAG, e.message ?: "Unknown error deleting SiteLink")
            throw e
        }
    }

    override suspend fun deleteSiteLinkLocal(siteLink: SiteLink) {
        try {
            siteLinkDao.deleteSiteLink(siteLink.toEntity())
            _siteLink.value = null
        } catch (e: Exception) {
            Log.e(TAG, e.message ?: "Unknown error deleting SiteLink from device")
            throw e
        }
    }


    override suspend fun addSiteLinkOffer(offer: Offer) {
        try {
            val request = AddSiteLinkOfferRequest(
                offerId = offer.id.toString(),
                name = offer.name,
                ussdCode = offer.ussdCode,
                price = offer.price,
                tag = offer.tag,
                type = offer.type
            )
            val response = apiService.addSiteLinkOffer(request)
            if (!response.isSuccessful) {
                throw Exception(
                    response.errorBody().toApiError()?.message
                        ?: "Error adding SiteLink offer. Please try again"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, e.toString())
            throw e
        }
    }

    override suspend fun deleteSiteLinkOffer(offer: Offer) {
        try {
            val response = apiService.deleteSiteLinkOffer(offer.id.toString())
            if (!response.isSuccessful) {
                val errorMessage = response.errorBody().toApiError()?.message
                throw Exception(errorMessage ?: "Error deleting SiteLink offer. Please try again")
            }
        } catch (e: Exception) {
            Log.e(TAG, e.toString())
            throw e
        }
    }

    override suspend fun getSiteLinkOffers(siteLink: SiteLink): List<Offer> {
        try {
            val response = apiService.getSiteLinkDetails(siteLink.id)
            if (!response.isSuccessful) {
                val errorMessage = response.errorBody().toApiError()?.message
                throw Exception(errorMessage ?: "Error getting SiteLink Offers. Please try again")
            }
            val offers = response.body()?.data?.offers

            return offers?.map { it.toDomain() } ?: emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "getSiteLinkOffers", e)
            throw e
        }
    }

    override suspend fun updateSiteLinkOffer(offer: Offer) {
        try {
            val request = UpdateSiteLinkOfferRequest(
                name = offer.name,
                ussdCode = offer.ussdCode,
                price = offer.price,
                tag = offer.tag?.name,
                type = offer.type.name
            )

            val response = apiService.updateSiteLinkOffer(offer.id.toString(), request)

            if (!response.isSuccessful) {
                val errorMessage = response.errorBody().toApiError()?.message
                throw Exception(errorMessage ?: "Error updating SiteLink offer. Please try again")
            }

        } catch (e: Exception) {
            Log.e(TAG, "getSiteLinkOffers", e)
            throw e
        }
    }

    override suspend fun checkUsernameAvailability(username: String): Boolean {
        return try {
            val response = apiService.checkUsernameAvailability(username)
            if (!response.isSuccessful) {
                val message = response.errorBody()?.toApiError()?.message
                throw Exception(message ?: "Error checking username availability")
            }
            val data = response.body()?.data
            Log.d(TAG, "Username availability response: $data")
            data?.available ?: false
        } catch (e: Exception) {
            Log.e(TAG, "Error checking username availability", e)
            throw e
        }
    }

    override suspend fun getMySiteLink(): SiteLink? {
        return try {
            val response = apiService.getMySiteLink()
            if (!response.isSuccessful) {
                val message = response.errorBody()?.toApiError()?.message
                throw Exception(message ?: "Error fetching my SiteLink")
            }
            val siteLinkResponse = response.body()?.data
            siteLinkResponse?.toDomain()
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching my SiteLink", e)
            null
        }
    }

    override suspend fun updateOfferRelayDevice(offerId: UUID, deviceId: String?) {
        val response = apiService.updateOfferRelayDevice(offerId.toString(), deviceId)
        if (!response.isSuccessful) {
            val message = response.errorBody()?.toApiError()?.message
            throw Exception(message ?: "Failed to update relay device")
        }
    }

    override suspend fun getMyDevices(): List<Device> {
        try {
            val response = apiService.getMyDevices()
            if (!response.isSuccessful) {
                val message = response.errorBody()?.toApiError()?.message
                throw Exception(message ?: "Failed to load devices")
            }
            return response.body()?.data?.map { it.toDomain() } ?: emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching devices", e)
            throw e
        }
    }
}