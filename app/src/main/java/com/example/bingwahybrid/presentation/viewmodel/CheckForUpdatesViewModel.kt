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
                val apkUrl = (updateState.value as UpdateState.UpdateRequired).apkUrl
                if (apkUrl.isBlank()) {
                    _snackbarMessage.value = "Unable to update app. Something is missing"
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

