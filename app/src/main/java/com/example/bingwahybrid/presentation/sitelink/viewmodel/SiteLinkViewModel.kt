package com.example.bingwahybrid.presentation.sitelink.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.devices.model.Device
import com.example.bingwahybrid.domain.enums.LoadingState
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.offers.usecase.GetOffersUseCase
import com.example.bingwahybrid.domain.repository.PaymentRepository
import com.example.bingwahybrid.domain.sitelink.enums.SiteLinkAccountType
import com.example.bingwahybrid.domain.sitelink.model.SiteLink
import com.example.bingwahybrid.domain.sitelink.repository.SiteLinkRepository
import com.example.bingwahybrid.domain.sitelink.usecase.DeleteSiteLinkOfferUseCase
import com.example.bingwahybrid.domain.sitelink.usecase.DeleteSiteLinkUseCase
import com.example.bingwahybrid.domain.sitelink.usecase.GetSiteLinkUseCase
import com.example.bingwahybrid.domain.sitelink.usecase.RequestSiteLinkUseCase
import com.example.bingwahybrid.domain.sitelink.usecase.SyncSiteLinkOffersUseCase
import com.example.bingwahybrid.domain.sitelink.usecase.UpdateSiteLinkUseCase
import com.example.bingwahybrid.domain.usecase.ActivateSiteLinkUseCase
import com.example.bingwahybrid.domain.usecase.AddSiteLinkOfferUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.UnknownHostException
import java.util.UUID
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class SiteLinkViewModel @Inject constructor(
    private val getSiteLinkUseCase: GetSiteLinkUseCase,
    private val requestSiteLinkUseCase: RequestSiteLinkUseCase,
    private val getOffersUseCase: GetOffersUseCase,
    private val addSiteLinkOfferUseCase: AddSiteLinkOfferUseCase,
    private val deleteSiteLinkOfferUseCase: DeleteSiteLinkOfferUseCase,
    private val activateSiteLinkUseCase: ActivateSiteLinkUseCase,
    private val updateSiteLinkUseCase: UpdateSiteLinkUseCase,
    private val deleteSiteLinkUseCase: DeleteSiteLinkUseCase,
    private val paymentRepository: PaymentRepository,
    private val syncSiteLinkOffersUseCase: SyncSiteLinkOffersUseCase,
    private val siteLinkRepository: SiteLinkRepository,
) : ViewModel() {
    val offers: StateFlow<List<Offer>> = getOffersUseCase.offers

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
        MutableStateFlow(SiteLinkAccountType.TILL)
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
    val deviceSelectionLoadingStates: StateFlow<Map<UUID, Boolean>> = _deviceSelectionLoadingStates.asStateFlow()

    private val _availableDevices = MutableStateFlow<List<Device>>(emptyList())
    val availableDevices: StateFlow<List<Device>> = _availableDevices.asStateFlow()
    private val _offerDevices = MutableStateFlow<Map<UUID, Device?>>(emptyMap())
    val offerDevices: StateFlow<Map<UUID, Device?>> = _offerDevices.asStateFlow()

    init {
        // Automatically update device mappings when devices or offers change
        viewModelScope.launch {
            kotlinx.coroutines.flow.combine(
                _availableDevices,
                offers,
            ) { devices, offers ->
                // Create a new device mapping based on current offers and available devices
                val newMapping = mutableMapOf<UUID, Device?>()
                offers.forEach { offer ->
                    offer.relayDevice?.let { deviceId ->
                        newMapping[offer.id] = devices.find { it.connectId == deviceId }
                    }
                }
                _offerDevices.value = newMapping
            }.collect()
        }
    }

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

    /**
     * Load online offers from the API
     * Returns true if successful, false otherwise
     */
    suspend fun loadOnlineOffers(): Boolean {
        return try {
            getOffersUseCase(remote = true)
            true
        } catch (e: Exception) {
            _errorMessage.value = e.message
            false
        }
    }

    /**
     * Fetch SiteLink data from the API
     * Returns true if successful, false otherwise
     */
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

    /**
     * Sync SiteLink phone numbers in the background
     */
    fun syncSiteLinkPhoneNumbers() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                paymentRepository.getAdminSiteLinkNumber()
            } catch (e: UnknownHostException) {
                _errorMessage.value =
                    "No internet connection. Please check your network and try again."
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }
        }
    }

    /**
     * Load all SiteLink data (offers, SiteLink info, and sync phone numbers)
     */
    fun loadAllSiteLinkData() {
        viewModelScope.launch {
            try {
                _isSiteLinkLoading.value = true
                // Load everything in parallel
                withContext(Dispatchers.IO) {
                    launch { loadOnlineOffers() }
                    launch { fetchMySiteLink() }
                    launch { loadDevices() }
                    launch { syncSiteLinkPhoneNumbers() }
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
                val currentSiteLink = _mySiteLink.value
                    ?: throw Exception("No SiteLink found")

                activateSiteLinkUseCase(newStatus, currentSiteLink)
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
        usernameCheckJob = viewModelScope.launch {
            if (_username.value.length < 3) {
                _isUsernameAvailable.value = null
                return@launch
            }

            delay(500) // Debounce typing
            _isCheckingUsername.value = true
            try {
                val isAvailable = withContext(Dispatchers.IO) {
                    siteLinkRepository.checkUsernameAvailability(_username.value)
                }
                _isUsernameAvailable.value = isAvailable
            } catch (e: CancellationException) {
                return@launch
            } catch (e: Exception) {
                _errorMessage.value = e.message
                _isUsernameAvailable.value = null
            } finally {
                _isCheckingUsername.value = false
            }
        }
    }

    fun getAndFillSiteLinkDetails() {
        viewModelScope.launch {
            try {
                val siteLink = mySiteLink.value ?: siteLinkRepository.getMySiteLink() ?: return@launch
                _siteName.value = siteLink.siteName
                _accountNumber.value = siteLink.accountNumber
                _accountType.value = siteLink.accountType
                _username.value = siteLink.username ?: ""
                _isSiteLinkActive.value = siteLink.isActive
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to load SiteLink details"
            }
        }
    }

    fun requestSiteLink() {
        viewModelScope.launch {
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

                _isLoading.value = false
                _siteLinkGenerationSuccess.value = true
                _successMessage.value = "SiteLink generated successfully"
            } catch (e: Exception) {
                _isLoading.value = false
                _siteLinkGenerationSuccess.value = false
                _errorMessage.value = e.message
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

                // Username validation
                if (username.isNotEmpty()) {
                    if (username.length < 3) {
                        throw Exception("Username must be at least 3 characters")
                    }
                }

                val siteLink = mySiteLink.value
                    ?: throw Exception("You don't seem to have a SiteLink. Please create one then try again")

                withContext(Dispatchers.IO) {
                    val updatedSiteLink = siteLink.copy(
                        siteName = siteName,
                        accountNumber = accountNumber,
                        accountType = accountType.value,
                        username = username.takeIf { it.isNotEmpty() } ?: siteLink.username
                    )

                    updateSiteLinkUseCase(updatedSiteLink)
                    _isLoading.value = false
                    _siteLinkUpdateSuccess.value = true
                    _successMessage.value = "SiteLink updated successfully"
                }
            } catch (e: Exception) {
                _isLoading.value = false
                _siteLinkUpdateSuccess.value = false
                _errorMessage.value = e.message
            }
        }
    }

    fun deleteSiteLink() {
        viewModelScope.launch {
            try {
                _isDeleting.value = true
                val currentSiteLink = mySiteLink.value
                    ?: throw Exception("No SiteLink found to delete.")

                withContext(Dispatchers.IO) {
                    deleteSiteLinkUseCase(currentSiteLink)
                }

                _isDeleting.value = false
                _deleteSuccess.value = true
                _successMessage.value = "SiteLink deleted successfully"
            } catch (e: Exception) {
                _isDeleting.value = false
                _deleteSuccess.value = false
                _errorMessage.value = e.message ?: "Failed to delete SiteLink"
            }
        }
    }

    fun addOfferToSiteLink(offer: Offer) {
        viewModelScope.launch {
            _loadingStates.value = _loadingStates.value.toMutableMap().apply {
                this[offer.id] = true
            }

            try {
                withContext(Dispatchers.IO) {
                    addSiteLinkOfferUseCase(offer)
                    getOffersUseCase(remote = true)
                }
                _successMessage.value = "Offer added successfully"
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

    fun removeSiteLinkOffer(offer: Offer) {
        viewModelScope.launch {
            _loadingStates.value = _loadingStates.value.toMutableMap().apply {
                this[offer.id] = true
            }

            try {
                withContext(Dispatchers.IO) {
                    deleteSiteLinkOfferUseCase(offer)
                    getOffersUseCase(remote = true)
                }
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
            val devices = siteLinkRepository.getMyDevices()
            _availableDevices.value = devices
        } catch (e: Exception) {
            when (e) {
                is UnknownHostException -> _errorMessage.value = "No internet connection"
                is CancellationException -> throw e
                else -> _errorMessage.value = e.message ?: "Failed to load devices"
            }
        }
    }

    fun updateOfferRelayDevice(offerId: UUID, device: Device?) {
        viewModelScope.launch {
            try {
                _deviceSelectionLoadingStates.value = _deviceSelectionLoadingStates.value.toMutableMap().apply {
                    this[offerId] = true
                }

                siteLinkRepository.updateOfferRelayDevice(offerId, device?.connectId)

                _offerDevices.value = _offerDevices.value.toMutableMap().apply {
                    this[offerId] = device
                }
            } catch (e: Exception) {
                when (e) {
                    is UnknownHostException -> _errorMessage.value = "No internet connection"
                    is CancellationException -> throw e
                    else -> _errorMessage.value = e.message ?: "Failed to update relay device"
                }
            } finally {
                _deviceSelectionLoadingStates.value = _deviceSelectionLoadingStates.value.toMutableMap().apply {
                    this[offerId] = false
                }
            }
        }
    }

    fun resetSnackbarMessage() {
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