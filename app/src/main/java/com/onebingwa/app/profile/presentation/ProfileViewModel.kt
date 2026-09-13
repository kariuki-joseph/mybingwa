package com.onebingwa.app.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onebingwa.app.home.application.HomeFacade
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.ports.inbound.DevicesPort
import com.onebingwa.app.worker.domain.GroupConfigSynchronizer
import com.onebingwa.app.worker.domain.GroupSubscription
import com.onebingwa.app.ports.outbound.WorkerCredentialPort
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val homeFacade: HomeFacade,
    private val devicesPort: DevicesPort,
    private val workerCredentials: WorkerCredentialPort,
    private val groupConfig: GroupConfigSynchronizer,
) : ViewModel() {
    val isOnline: StateFlow<Boolean> = homeFacade.centrifugoConnectionState
        .map { it == ConnectionState.CONNECTED }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val currentDevice: StateFlow<Device?> = devicesPort.observeCurrentDevice()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            devicesPort.getCachedCurrentDevice(),
        )

    val memberships: StateFlow<List<GroupSubscription>> = workerCredentials.observeMemberships()
        .map { it.toList() }
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            workerCredentials.memberships().toList(),
        )

    private val _leavingNamespace = MutableStateFlow<String?>(null)
    val leavingNamespace: StateFlow<String?> = _leavingNamespace.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { groupConfig.refreshProfiles() }
        }
    }

    fun leaveGroup(namespace: String) {
        if (_leavingNamespace.value != null) return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _leavingNamespace.value = namespace
                groupConfig.unsubscribe(namespace)
                if (workerCredentials.getMemberships().isEmpty()) {
                    homeFacade.disconnectCentrifugo()
                    _message.value = "Left the device group"
                } else {
                    _message.value = "Left one group"
                }
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not leave group"
            } finally {
                _leavingNamespace.value = null
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
