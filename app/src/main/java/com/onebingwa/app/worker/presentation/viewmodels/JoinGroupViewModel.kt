package com.onebingwa.app.worker.presentation.viewmodels

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onebingwa.app.home.application.HomeFacade
import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.application.ports.inbound.DevicesPort
import com.onebingwa.app.sim.domain.PreferredSimDecision
import com.onebingwa.app.sim.domain.PreferredSimPrompt
import com.onebingwa.app.sim.domain.PreferredSimTrigger
import com.onebingwa.app.sim.domain.PreferredSimUseCase
import com.onebingwa.app.worker.domain.GroupConfigSynchronizer
import com.onebingwa.app.messaging.infrastructure.fcm.FcmTokenRegistrationHelper
import com.onebingwa.app.worker.application.ports.outbound.GroupJoinPort
import com.onebingwa.app.worker.domain.QrParseException
import com.onebingwa.app.worker.domain.QrParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class JoinGroupUiState(
    val busy: Boolean = false,
    val status: String? = null,
    val error: String? = null,
    val joined: Boolean = false,
    val deviceName: String? = null,
    val preferredSimPrompt: PreferredSimPrompt? = null,
)

@HiltViewModel
class JoinGroupViewModel @Inject constructor(
    private val groupJoinPort: GroupJoinPort,
    private val groupConfig: GroupConfigSynchronizer,
    private val devicesPort: DevicesPort,
    private val homeFacade: HomeFacade,
    private val preferredSim: PreferredSimUseCase,
    private val fcmTokenRegistrationHelper: FcmTokenRegistrationHelper,
) : ViewModel() {

    private val _uiState = MutableStateFlow(JoinGroupUiState())
    val uiState: StateFlow<JoinGroupUiState> = _uiState.asStateFlow()

    fun onQrScanned(raw: String) {
        val current = _uiState.value
        if (current.busy || current.joined || current.preferredSimPrompt != null) return
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = JoinGroupUiState(busy = true, status = "Checking join code…")
            try {
                val payload = QrParser.parse(raw)
                val clusterName = groupJoinPort.preview(payload)
                _uiState.value = _uiState.value.copy(status = "Joining $clusterName…")
                val enrollment = groupJoinPort.enroll(payload, Build.MODEL.orEmpty())
                val slug = enrollment.slug.ifBlank { enrollment.namespace }
                val deviceId = enrollment.deviceId.ifBlank { slug }
                val deviceName = enrollment.deviceName.ifBlank { enrollment.clusterName }
                    .ifBlank { slug }
                devicesPort.acceptJoinedDevice(
                    Device.create(
                        id = deviceId,
                        slug = slug,
                        displayName = deviceName,
                    ),
                )
                groupConfig.applyEnrollment(enrollment)
                fcmTokenRegistrationHelper.registerFcmToken()
                if (!enrollment.isConnect()) {
                    runCatching { homeFacade.connectCentrifugo() }
                }
                finishJoin(deviceName)
            } catch (e: QrParseException) {
                _uiState.value = JoinGroupUiState(error = e.message ?: "That QR is not a join code")
            } catch (e: Exception) {
                _uiState.value = JoinGroupUiState(
                    error = e.message ?: "Could not join this group",
                )
            }
        }
    }

    fun confirmPreferredSim(slot: Int) {
        val current = _uiState.value
        if (current.preferredSimPrompt == null || current.joined) return
        viewModelScope.launch(Dispatchers.IO) {
            preferredSim.confirm(slot)
            _uiState.value = JoinGroupUiState(
                joined = true,
                deviceName = current.deviceName,
                status = current.deviceName?.let { "Joined as $it" },
            )
        }
    }

    private suspend fun finishJoin(deviceName: String) {
        when (val decision = preferredSim.evaluate(PreferredSimTrigger.GROUP_JOIN)) {
            PreferredSimDecision.Hidden,
            is PreferredSimDecision.AutoSelected,
            -> _uiState.value = JoinGroupUiState(
                joined = true,
                deviceName = deviceName,
                status = "Joined as $deviceName",
            )
            is PreferredSimDecision.NeedsChoice -> _uiState.value = JoinGroupUiState(
                deviceName = deviceName,
                preferredSimPrompt = decision.prompt,
                status = "Choose your preferred SIM",
            )
        }
    }

    fun clearError() {
        if (!_uiState.value.busy) {
            _uiState.value = _uiState.value.copy(error = null)
        }
    }
}
