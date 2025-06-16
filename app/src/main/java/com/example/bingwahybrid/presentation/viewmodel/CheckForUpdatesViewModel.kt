package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.model.UpdateState
import com.example.bingwahybrid.domain.repository.AppUpdateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CheckForUpdatesViewModel @Inject constructor(
    private val appUpdateRepository: AppUpdateRepository,
) : ViewModel() {
    val updateState: StateFlow<UpdateState> = appUpdateRepository.updateState

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage


    init {
        checkForUpdate()
    }

    fun checkForUpdate() {
        viewModelScope.launch {
            appUpdateRepository.checkForUpdates()
        }
    }

    fun installUpdate() {
        when (updateState.value) {
            is UpdateState.UpdateRequired -> {
                val updateRequired = updateState.value as UpdateState.UpdateRequired
                val apkUrl = updateRequired.apkUrl
                
                if (apkUrl.isBlank()) {
                    // Offline scenario - show message to connect to internet
                    val versionText = if (updateRequired.versionCode == "Latest") {
                        "a new version"
                    } else {
                        "version ${updateRequired.versionCode}"
                    }
                    _snackbarMessage.value = "Please connect to the internet to download the update. $versionText is available."
                    return
                }
                
                appUpdateRepository.downloadAndInstall(apkUrl)
            }

            else -> {}
        }
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }

}

