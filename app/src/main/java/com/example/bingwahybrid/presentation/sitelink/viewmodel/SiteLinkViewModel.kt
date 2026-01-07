package com.example.bingwahybrid.presentation.sitelink.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.devices.model.Device
import com.example.bingwahybrid.domain.devices.repository.DeviceRepository
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.sitelink.enums.SiteLinkAccountType
import com.example.bingwahybrid.domain.sitelink.model.SiteLink
import com.example.bingwahybrid.domain.sitelink.repository.SiteLinkRepository
import com.example.bingwahybrid.domain.sitelink.usecase.DeleteSiteLinkOfferUseCase
import com.example.bingwahybrid.domain.sitelink.usecase.DeleteSiteLinkUseCase
import com.example.bingwahybrid.domain.sitelink.usecase.GetSiteLinkUseCase
import com.example.bingwahybrid.domain.sitelink.usecase.RequestSiteLinkUseCase
import com.example.bingwahybrid.domain.sitelink.usecase.UpdateSiteLinkUseCase
import com.example.bingwahybrid.domain.usecase.ActivateSiteLinkUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import java.net.UnknownHostException
import java.util.UUID
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

private const val TAG = "SiteLinkViewModel"

@HiltViewModel
class SiteLinkViewModel @Inject constructor(
    private val getSiteLinkUseCase: GetSiteLinkUseCase,
    private val requestSiteLinkUseCase: RequestSiteLinkUseCase,
    private val offerRepository: OfferRepository,
    private val deleteSiteLinkOfferUseCase: DeleteSiteLinkOfferUseCase,
    private val activateSiteLinkUseCase: ActivateSiteLinkUseCase,
    private val updateSiteLinkUseCase: UpdateSiteLinkUseCase,
    private val deleteSiteLinkUseCase: DeleteSiteLinkUseCase,
    private val siteLinkRepository: SiteLinkRepository,
    private val deviceRepository: DeviceRepository
) : ViewModel() {
    private val _onlineOffers = MutableStateFlow<List<Offer>>(emptyList())
    val onlineOffers: StateFlow<List<Offer>> = _onlineOffers.asStateFlow()

    private val _mySiteLink = MutableStateFlow<SiteLink?>(null)
    val mySiteLink: StateFlow<SiteLink?> = _mySiteLink.asStateFlow()

    private val _isSiteLinkLoading = MutableStateFlow(false)
    val isSiteLinkLoading: StateFlow<Boolean> = _isSiteLinkLoading.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _loadingStates =
        MutableStateFlow(mutableMapOf<UUID, Boolean>())
    val loadingStates: StateFlow<Map<UUID, Boolean>> = _loadingStates

    private val _siteLinkGenerationSuccess =
        MutableStateFlow(false)
    val siteLinkGenerationSuccess: StateFlow<Boolean> = _siteLinkGenerationSuccess.asStateFlow()

    private val _siteLinkUpdateSuccess =
        MutableStateFlow(false)
    val updateSuccess: StateFlow<Boolean> = _siteLinkUpdateSuccess.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage =
        MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _isDeleting = MutableStateFlow(false)
    val isDeleting: StateFlow<Boolean> = _isDeleting.asStateFlow()

    private val _deleteSuccess = MutableStateFlow(false)
    val deleteSuccess: StateFlow<Boolean> = _deleteSuccess.asStateFlow()


    private val _siteName = MutableStateFlow("")
    val siteName: StateFlow<String> = _siteName.asStateFlow()

    private val _accountNumber = MutableStateFlow("")
    val accountNumber: StateFlow<String> = _accountNumber.asStateFlow()

    private val _accountType =
        MutableStateFlow(SiteLinkAccountType.MPESA)
    val accountType: StateFlow<SiteLinkAccountType> = _accountType.asStateFlow()

    private val _isSiteLinkActive =
        MutableStateFlow(false)
    val isSiteLinkActive: StateFlow<Boolean> = _isSiteLinkActive.asStateFlow()

    private val _username = MutableStateFlow("")
    val username: StateFlow<String> = _username.asStateFlow()

    private val _isUsernameAvailable = MutableStateFlow<Boolean?>(null)
    val isUsernameAvailable: StateFlow<Boolean?> = _isUsernameAvailable.asStateFlow()

    private val _isCheckingUsername = MutableStateFlow(false)
    val isCheckingUsername: StateFlow<Boolean> = _isCheckingUsername.asStateFlow()


    private var usernameCheckJob: Job? = null

    private val _deviceSelectionLoadingStates = MutableStateFlow<Map<UUID, Boolean>>(emptyMap())
    val deviceSelectionLoadingStates: StateFlow<Map<UUID, Boolean>> =
        _deviceSelectionLoadingStates.asStateFlow()

    private val _myDevices = MutableStateFlow<List<Device>>(emptyList())
    val myDevices: StateFlow<List<Device>> = _myDevices.asStateFlow()

    val offerDevice: StateFlow<Map<UUID, Device?>> = kotlinx.coroutines.flow
        .combine(onlineOffers, myDevices) { offers, devices ->
            offers.mapNotNull { offer ->
                devices.find { d -> d.connectId == offer.relayDevice?.takeIf { it.isNotBlank() } }
                    ?.let { device -> offer.id to device }
            }.toMap()
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyMap()
        )

    fun onSiteNameChanged(name: String) {
        _siteName.value = name
    }

    fun onAccountNumberChanged(acc: String) {
        _accountNumber.value = acc
    }

    fun onAccountTypeChanged(acc: SiteLinkAccountType) {
        _accountType.value = acc
    }

    fun onUsernameChanged(newUsername: String) {
        _username.value = newUsername
        checkUsernameAvailability()
    }

    suspend fun fetchSiteLinkOffers() {
        try {
            val onlineOffers = offerRepository.getRemoteOffers(channel = "sitelink")
            _onlineOffers.value = onlineOffers
        } catch (e: Exception) {
            _errorMessage.value = e.message
        }
    }

    suspend fun fetchMySiteLink(): Boolean {
        return try {
            val result = getSiteLinkUseCase()
            _mySiteLink.value = result
            _isSiteLinkActive.value = result?.isActive ?: false
            true
        } catch (e: Exception) {
            _errorMessage.value = e.message
            _mySiteLink.value = null
            false
        }
    }

    fun loadAllSiteLinkData() {
        viewModelScope.launch {
            _isSiteLinkLoading.value = true
            try {
                supervisorScope {
                    launch(Dispatchers.IO) {
                        runCatching { fetchMySiteLink() }
                    }

                    launch(Dispatchers.IO) {
                        runCatching { fetchSiteLinkOffers() }
                    }

                    launch(Dispatchers.IO) {
                        runCatching { loadDevices() }
                    }
                }

            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isSiteLinkLoading.value = false
            }
        }
    }

    fun onSiteLinkActiveStatusChanged(newStatus: Boolean) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val currentSiteLink = mySiteLink.value
                    ?: throw Exception("No SiteLink found")

                activateSiteLinkUseCase(currentSiteLink, newStatus)

                _isSiteLinkActive.value = newStatus
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun checkUsernameAvailability() {
        usernameCheckJob?.cancel()
        usernameCheckJob = viewModelScope.launch(Dispatchers.IO) {
            if (username.value.length < 3) {
                _isUsernameAvailable.value = null
                return@launch
            }

            delay(500) // debounce typing
            _isCheckingUsername.value = true

            runCatching {
                siteLinkRepository.checkUsernameAvailability(username.value)
            }.onSuccess { isAvailable ->
                _isUsernameAvailable.value = isAvailable
            }.onFailure { e ->
                if (e !is CancellationException) {
                    _errorMessage.value = e.message
                    _isUsernameAvailable.value = null
                }

                if (e is UnknownHostException) {
                    _errorMessage.value = "No internet connection"
                }
            }

            _isCheckingUsername.value = false
        }
    }

    fun getAndFillSiteLinkDetails() {
        viewModelScope.launch {
            _isSiteLinkLoading.value = true
            try {
                val siteLink =
                    mySiteLink.value ?: siteLinkRepository.getMySiteLink() ?: return@launch
                _mySiteLink.value = siteLink
                _siteName.value = siteLink.siteName
                _accountNumber.value = siteLink.accountNumber
                _accountType.value = siteLink.accountType
                _username.value = siteLink.username ?: ""
                _isSiteLinkActive.value = siteLink.isActive
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to load SiteLink details"
            } finally {
                _isSiteLinkLoading.value = false
            }
        }
    }

    fun requestSiteLink() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isLoading.value = true
                val siteName = _siteName.value
                val accountNumber = _accountNumber.value
                val isTill = accountType.value == SiteLinkAccountType.TILL
                val isMpesa = accountType.value == SiteLinkAccountType.MPESA

                if (siteName.isEmpty()) {
                    throw Exception("Site Name cannot be empty")
                }

                if (siteName.length <= 3) {
                    throw Exception("Site Name too short")
                }

                if (accountNumber.isEmpty()) {
                    if (isTill) {
                        throw Exception("Till Number cannot be empty")
                    } else {
                        throw Exception("M-Pesa Number cannot be empty")
                    }
                }

                if (isMpesa && accountNumber.length < 10) {
                    throw Exception("M-Pesa number too short")
                }
                if (isMpesa && accountNumber.length > 14) {
                    throw Exception("M-Pesa Number too long")
                }

                withContext(Dispatchers.IO) {
                    requestSiteLinkUseCase(
                        siteName = siteName,
                        accountNumber = accountNumber,
                        accountType = accountType.value,
                        username = _username.value
                    )
                }

                _siteLinkGenerationSuccess.value = true
                _successMessage.value = "SiteLink generated successfully"
            } catch (e: Exception) {
                _siteLinkGenerationSuccess.value = false
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateSiteLink() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val siteName = _siteName.value
                val accountNumber = _accountNumber.value
                val username = _username.value
                val isTill = accountType.value == SiteLinkAccountType.TILL
                val isMpesa = accountType.value == SiteLinkAccountType.MPESA

                if (siteName.isEmpty()) {
                    throw Exception("Site Name cannot be empty")
                }
                if (siteName.length <= 3) {
                    throw Exception("Site Name too short")
                }
                if (accountNumber.isEmpty()) {
                    if (isTill) {
                        throw Exception("Till Number cannot be empty")
                    } else {
                        throw Exception("M-Pesa Number cannot be empty")
                    }
                }

                if (isMpesa && accountNumber.length < 10) {
                    throw Exception("M-Pesa number too short")
                }

                if (isMpesa && accountNumber.length > 14) {
                    throw Exception("M-Pesa Number too long")
                }

                if (username.isNotEmpty()) {
                    if (username.length < 3) {
                        throw Exception("Username must be at least 3 characters")
                    }
                }

                val siteLink = mySiteLink.value
                    ?: throw Exception("You don't seem to have a SiteLink. Please create one then try again")

                val updatedSiteLink = siteLink.copy(
                    siteName = siteName,
                    accountNumber = accountNumber,
                    accountType = accountType.value,
                    username = username.takeIf { it.isNotEmpty() } ?: siteLink.username
                )

                updateSiteLinkUseCase(updatedSiteLink)
                _siteLinkUpdateSuccess.value = true
                _successMessage.value = "SiteLink updated successfully"
            } catch (e: Exception) {
                _siteLinkUpdateSuccess.value = false
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteSiteLink() {
        viewModelScope.launch {
            try {
                _isDeleting.value = true
                val currentSiteLink = mySiteLink.value
                    ?: throw Exception("No SiteLink found to delete.")
                deleteSiteLinkUseCase(currentSiteLink)
                _deleteSuccess.value = true
                _successMessage.value = "SiteLink deleted successfully"
            } catch (e: Exception) {
                _deleteSuccess.value = false
                _errorMessage.value = e.message ?: "Failed to delete SiteLink"
            } finally {
                _isDeleting.value = false
            }
        }
    }

    fun removeSiteLinkOffer(offer: Offer) {
        viewModelScope.launch {
            _loadingStates.value = _loadingStates.value.toMutableMap().apply {
                this[offer.id] = true
            }

            try {
                deleteSiteLinkOfferUseCase(offer)
                fetchSiteLinkOffers()
                _successMessage.value = "Offer removed successfully"
            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value = e.message
            } finally {
                _loadingStates.value = _loadingStates.value.toMutableMap().apply {
                    this[offer.id] = false
                }
            }
        }
    }

    private suspend fun loadDevices() {
        try {
            val devices = deviceRepository.getMyDevices()
            _myDevices.value = devices
        } catch (e: Exception) {
            when (e) {
                is UnknownHostException -> _errorMessage.value = "No internet connection"
                is CancellationException -> throw e
                else -> _errorMessage.value = e.message ?: "Failed to load devices"
            }
        }
    }

    fun updateOfferProcessingDevice(offerId: UUID, device: Device?) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _deviceSelectionLoadingStates.value =
                    _deviceSelectionLoadingStates.value.toMutableMap().apply {
                        this[offerId] = true
                    }

                siteLinkRepository.updateProcessingDevice(offerId, device?.connectId)
                fetchSiteLinkOffers()
            } catch (e: Exception) {
                when (e) {
                    is UnknownHostException -> _errorMessage.value = "No internet connection"
                    is CancellationException -> throw e
                    else -> _errorMessage.value = e.message ?: "Failed to update relay device"
                }
            } finally {
                _deviceSelectionLoadingStates.value =
                    _deviceSelectionLoadingStates.value.toMutableMap().apply {
                        this[offerId] = false
                    }
            }
        }
    }

    fun resetSnackBarMessage() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    fun resetDeleteSuccess() {
        _deleteSuccess.value = false
    }

    fun resetUpdateSuccess() {
        _siteLinkUpdateSuccess.value = false
    }
}