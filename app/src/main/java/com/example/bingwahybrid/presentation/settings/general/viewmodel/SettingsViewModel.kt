package com.example.bingwahybrid.presentation.settings.general.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.local.database.DatabaseInitializer
import com.example.bingwahybrid.domain.auth.models.Agent
import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotRepository
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.ProcessingMode
import com.example.bingwahybrid.domain.enums.SimCard
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.settings.repository.AccessibilityRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.infrastructure.contacts.PhonebookContactsSyncCoordinator
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.settings.general.components.DeactivateStrictModeOffersDialog
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository,
    private val databaseInitializer: DatabaseInitializer,
    private val accessibilityRepository: AccessibilityRepository,
    private val engageBotRepository: EngageBotRepository,
    private val phonebookContactsSyncCoordinator: PhonebookContactsSyncCoordinator,
    private val offerRepository: OfferRepository
) : ViewModel() {

    private val _ussdSimCard = MutableStateFlow(SimCard.SIM_ONE)
    val ussdSimCard: StateFlow<SimCard> = _ussdSimCard

    private val _paymentSimCards = MutableStateFlow<List<SimCard>>(emptyList())
    val paymentSimCards: StateFlow<List<SimCard>> = _paymentSimCards

    private val _snackBarMessage = MutableStateFlow<String?>(null)
    val snackBarMessage: StateFlow<String?> = _snackBarMessage

    private val _initialRoute = MutableStateFlow<Route>(Route.SplashScreen)
    val initialRoute: StateFlow<Route> = _initialRoute

    val agent: StateFlow<Agent?> = authRepository.agent

    private val _settings = MutableStateFlow<Map<AppSetting, Boolean>>(emptyMap())
    val settings: StateFlow<Map<AppSetting, Boolean>> = _settings

    private val _processingMode = MutableStateFlow(settingsRepository.processingMode.value)
    val processingMode: StateFlow<ProcessingMode> = _processingMode.asStateFlow()

    private val _engageBotActive = MutableStateFlow(false)
    val engageBotActive: StateFlow<Boolean> = _engageBotActive.asStateFlow()

    val accessibilityStatusFlow = accessibilityRepository.accessibilityStatusFlow

    private val _showDeactivateStrictModeOffersDialog = MutableStateFlow(false)
    val showDeactivateStrictModeOffersDialog: StateFlow<Boolean> =
        _showDeactivateStrictModeOffersDialog.asStateFlow()

    // for reverting when  dialog is dismissed
    private val _currentSetting = MutableStateFlow<AppSetting?>(null)

    init {
        getAgent()
        getSettings()
        getEngageBotActive()
    }

    private fun getAgent() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                authRepository.getLoggedInAgent()
            } catch (e: Exception) {
                _snackBarMessage.value = e.message.toString()
            }
        }
    }

    private fun getSettings() {
        viewModelScope.launch(Dispatchers.IO) {
            val settingsMap = mutableMapOf<AppSetting, Boolean>()
            AppSetting.entries.forEach { setting ->
                val settingValue = settingsRepository.getSetting(setting).toBoolean()
                settingsMap[setting] = settingValue
            }

            _settings.value = settingsMap
        }
    }

    fun updateSetting(setting: AppSetting, isChecked: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val updatedSettings = _settings.value.toMutableMap()
                // toggle for USSD
                if (setting == AppSetting.DIAL_USSD_VIA_SIM_1 && isChecked) {
                    settingsRepository.saveSetting(AppSetting.DIAL_USSD_VIA_SIM_2, false.toString())
                    updatedSettings[AppSetting.DIAL_USSD_VIA_SIM_2] = false
                } else if (setting == AppSetting.DIAL_USSD_VIA_SIM_2 && isChecked) {
                    settingsRepository.saveSetting(AppSetting.DIAL_USSD_VIA_SIM_1, false.toString())
                    updatedSettings[AppSetting.DIAL_USSD_VIA_SIM_1] = false
                }

                // toggle for SMS
                if (setting == AppSetting.SEND_SMS_VIA_SIM_1 && isChecked) {
                    settingsRepository.saveSetting(AppSetting.SEND_SMS_VIA_SIM_2, false.toString())
                    updatedSettings[AppSetting.SEND_SMS_VIA_SIM_2] = false
                } else if (setting == AppSetting.SEND_SMS_VIA_SIM_2 && isChecked) {
                    settingsRepository.saveSetting(AppSetting.SEND_SMS_VIA_SIM_1, false.toString())
                    updatedSettings[AppSetting.SEND_SMS_VIA_SIM_1] = false
                }

                if (setting == AppSetting.HYBRID_PORTAL_ACTIVE && isChecked) {
                    val canEnable = attemptEnableHybridPortal()
                    if (!canEnable) {
                        return@launch
                    }
                }

                updatedSettings[setting] = isChecked
                settingsRepository.saveSetting(setting, isChecked.toString())
                if (setting == AppSetting.AUTO_SAVE_CONTACTS && isChecked) {
                    phonebookContactsSyncCoordinator.refreshRegistration()
                }
                _settings.value = updatedSettings

                validateOfferStrictModeDependencies(setting, isChecked)
            } catch (e: Exception) {
                _snackBarMessage.value = e.message
            }
        }
    }

    private suspend fun attemptEnableHybridPortal(): Boolean {
        val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

        if (connectId.isEmpty()) {
            throw Exception("Please generate a Connect ID before using this feature")
        }

        val hasPaid = true
        return hasPaid
    }

    fun setUssdSimCard(simCard: SimCard) {
        _ussdSimCard.value = simCard
    }

    fun onPaymentSimChanged(simCard: SimCard) {
        val currentSimCards = _paymentSimCards.value.toMutableList()
        if (currentSimCards.contains(simCard)) {
            currentSimCards.remove(simCard)
        } else {
            currentSimCards.add(simCard)
        }
        _paymentSimCards.value = currentSimCards
    }

    fun initializeApp() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val hasFinishedOnboardingScreens = settingsRepository.isOnBoardingCompleted()
                val isLoggedIn = settingsRepository.getSetting(AppSetting.AGENT_ID).isNotEmpty()

                when {
                    hasFinishedOnboardingScreens && isLoggedIn -> {
                        _initialRoute.value = Route.Home
                    }

                    hasFinishedOnboardingScreens && !isLoggedIn -> {
                        delay(1500)
                        _initialRoute.value = Route.Login
                    }

                    !hasFinishedOnboardingScreens && isLoggedIn -> {
                        _initialRoute.value = Route.Home
                    }

                    else -> {
                        delay(200)
                        _initialRoute.value = Route.OnboardingScreen1
                    }
                }

                databaseInitializer.initialize()
                settingsRepository.getSetting(AppSetting.AUTO_SAVE_CONTACTS).toBoolean()
            } catch (e: Exception) {
                _initialRoute.value = Route.OnboardingScreen1
                databaseInitializer.initialize()
            }
        }
    }

    fun setOnboardingCompleted() {
        viewModelScope.launch(Dispatchers.IO) {
            settingsRepository.setOnBoardingCompleted()
        }
    }

    fun resetSnackbarMessage() {
        _snackBarMessage.value = null
    }

    fun setProcessingMode(processingMode: ProcessingMode) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                settingsRepository.setProcessingMode(processingMode)
                _processingMode.value = processingMode
            } catch (e: Exception) {
                _snackBarMessage.value = e.message
            }
        }
    }

    fun checkAccessibilityActiveStatus() {
        viewModelScope.launch {
            accessibilityRepository.requestAccessibilityStatus()
        }
    }

    private fun getEngageBotActive() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val engageBot = engageBotRepository.getEngageBot()
                _engageBotActive.value = engageBot.isActive
            } catch (e: Exception) {
                _snackBarMessage.value = e.message
            }
        }
    }

    fun toggleEngageBotActive(isActive: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val engageBot = engageBotRepository.getEngageBot()
                val updatedEngageBot = engageBot.copy(isActive = isActive)
                engageBotRepository.saveEngageBot(updatedEngageBot)
                _engageBotActive.value = isActive
            } catch (e: Exception) {
                _snackBarMessage.value = e.message
            }
        }
    }

    fun hideDeactivateStrictModeOffersDialog() {
        _showDeactivateStrictModeOffersDialog.value = false
    }

    fun onDismissDeactivateStrictMode() {
        viewModelScope.launch(Dispatchers.IO) {
            _showDeactivateStrictModeOffersDialog.value = false
            _currentSetting.value?.let { settingsRepository.saveSetting(it, true.toString()) }
            // refresh settings
            getSettings()
        }
    }

    private fun validateOfferStrictModeDependencies(setting: AppSetting, isChecked: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val hasStrictModeOffers = offerRepository.getAllOffers().any { it.strictMode }
            val dialViaSim1 = settingsRepository.getSetting(AppSetting.DIAL_USSD_VIA_SIM_1)
            val dialingSimSlot = if (dialViaSim1.toBoolean()) 0 else 1

            if (setting == AppSetting.DIAL_USSD_VIA_SIM_1 && isChecked && hasStrictModeOffers) {
                settingsRepository.saveSetting(
                    AppSetting.RECEIVE_PAYMENTS_VIA_SIM_1,
                    true.toString()
                )
            }

            if (setting == AppSetting.DIAL_USSD_VIA_SIM_2 && isChecked && hasStrictModeOffers) {
                settingsRepository.saveSetting(
                    AppSetting.RECEIVE_PAYMENTS_VIA_SIM_2,
                    true.toString()
                )
            }

            if (setting == AppSetting.RECEIVE_PAYMENTS_VIA_SIM_1 && !isChecked && dialingSimSlot == 0 && hasStrictModeOffers) {
                _showDeactivateStrictModeOffersDialog.value = true
                _currentSetting.value = AppSetting.RECEIVE_PAYMENTS_VIA_SIM_1

            }

            if (setting == AppSetting.RECEIVE_PAYMENTS_VIA_SIM_2 && !isChecked && dialingSimSlot == 1 && hasStrictModeOffers) {
                _showDeactivateStrictModeOffersDialog.value = true
                _currentSetting.value = AppSetting.RECEIVE_PAYMENTS_VIA_SIM_2
            }

            // refresh settings UI
            getSettings()
        }
    }
}