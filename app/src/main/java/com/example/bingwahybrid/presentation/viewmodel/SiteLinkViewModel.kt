package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.model.AppSetting
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.SiteLink
import com.example.bingwahybrid.domain.model.SiteLinkAccountType
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.usecase.ActivateSiteLinkUseCase
import com.example.bingwahybrid.domain.usecase.AddSiteLinkOfferUseCase
import com.example.bingwahybrid.domain.usecase.DeleteSiteLinkOfferUseCase
import com.example.bingwahybrid.domain.usecase.GetOffersUseCase
import com.example.bingwahybrid.domain.usecase.GetSiteLinkUseCase
import com.example.bingwahybrid.domain.usecase.RequestSiteLinkUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SiteLinkViewModel @Inject constructor(
    private val getSiteLinkUseCase: GetSiteLinkUseCase,
    private val requestSiteLinkUseCase: RequestSiteLinkUseCase,
    private val getOffersUseCase: GetOffersUseCase,
    private val addSiteLinkOfferUseCase: AddSiteLinkOfferUseCase,
    private val deleteSiteLinkOfferUseCase: DeleteSiteLinkOfferUseCase,
    private val prefsRepository: PrefsRepository,
    private val activateSiteLinkUseCase: ActivateSiteLinkUseCase
) : ViewModel() {
    val siteLink: StateFlow<SiteLink?> = getSiteLinkUseCase.siteLink
    val offers: StateFlow<List<Offer>> = getOffersUseCase.offers

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _siteLinkGenerationSuccess = MutableStateFlow(false)
    val siteLinkGenerationSuccess: StateFlow<Boolean> = _siteLinkGenerationSuccess.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _siteName = MutableStateFlow("")
    val siteName: StateFlow<String> = _siteName.asStateFlow()

    private val _accountNumber = MutableStateFlow("")
    val accountNumber: StateFlow<String> = _accountNumber.asStateFlow()

    private var accountType = SiteLinkAccountType.TILL

    private val _processSiteLinkMessages = MutableStateFlow(false)
    val isSiteLinkActive: StateFlow<Boolean> = _processSiteLinkMessages.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            getSiteLinkUseCase()
            getOffersUseCase()

        }
        getSiteLinkActiveStatus()
    }

    private fun getSiteLinkActiveStatus() {
        viewModelScope.launch {
            try {
                val processMessages = prefsRepository.getSetting(AppSetting.PROCESS_SITE_LINK_MESSAGES).toBoolean()
                if (processMessages) {
                    _processSiteLinkMessages.value = true
                }
            } catch (e: Exception) {
                _processSiteLinkMessages.value = false
            }
        }
    }

    fun onSiteLinkActiveStatusChanged(status: Boolean) {
        viewModelScope.launch {
            try {
                _processSiteLinkMessages.value = status
                activateSiteLinkUseCase(status)
                _successMessage.value = "SiteLink ${if (status) "activated" else "deactivated"} successfully"
            } catch (e: Exception){
                _processSiteLinkMessages.value = !status
                _errorMessage.value = e.message
            }
        }
    }

    fun onSiteNameChanged(name: String) {
        _siteName.value = name
    }

    fun onAccountNumberChanged(acc: String) {
        _accountNumber.value = acc
    }

    fun onAccountTypeChanged(acc: SiteLinkAccountType) {
        accountType = acc
    }

    fun requestSiteLink() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val siteName = _siteName.value
                val accountNumber = _accountNumber.value

                val isTill = accountType == SiteLinkAccountType.TILL
                val isMpesa = accountType == SiteLinkAccountType.MPESA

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
                        accountType = accountType
                    )
                }
                _isLoading.value = false
                _successMessage.value = "SiteLink generated Successfully"

            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value = e.message
            }
        }
    }

    fun addSiteLinkOffer(offer: Offer) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    addSiteLinkOfferUseCase(offer)
                    getOffersUseCase()
                }
                _successMessage.value = "Offer added successfully"

            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value = e.message
            }
        }
    }

    fun removeSiteLinkOffer(offer: Offer) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    deleteSiteLinkOfferUseCase(offer)
                    getOffersUseCase()
                }
                _successMessage.value = "Offer removed successfully"

            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value = e.message
            }
        }
    }

    fun resetSnackbarMessage() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}