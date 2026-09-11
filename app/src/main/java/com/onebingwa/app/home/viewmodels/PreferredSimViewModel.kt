package com.onebingwa.app.home.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onebingwa.app.sim.domain.PreferredSimDecision
import com.onebingwa.app.sim.domain.PreferredSimPrompt
import com.onebingwa.app.sim.domain.PreferredSimTrigger
import com.onebingwa.app.sim.domain.PreferredSimUseCase
import com.onebingwa.app.sim.domain.SimCardService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class PreferredSimViewModel @Inject constructor(
    private val preferredSim: PreferredSimUseCase,
    private val simCardService: SimCardService,
) : ViewModel() {

    private val _prompt = MutableStateFlow<PreferredSimPrompt?>(null)
    val prompt: StateFlow<PreferredSimPrompt?> = _prompt.asStateFlow()

    private val evaluateMutex = Mutex()
    private var hasJoinedGroup: Boolean = false

    init {
        viewModelScope.launch(Dispatchers.IO) {
            simCardService.observeAvailableSims().distinctUntilChanged().collect {
                refresh(hasJoinedGroup)
            }
        }
    }

    fun refresh(hasJoinedGroup: Boolean) {
        this.hasJoinedGroup = hasJoinedGroup
        viewModelScope.launch(Dispatchers.IO) {
            evaluateMutex.withLock {
                when (val decision = preferredSim.evaluate(
                    trigger = PreferredSimTrigger.CONFIG_CHECK,
                    hasJoinedGroup = this@PreferredSimViewModel.hasJoinedGroup,
                )) {
                    PreferredSimDecision.Hidden,
                    is PreferredSimDecision.AutoSelected,
                    -> _prompt.value = null
                    is PreferredSimDecision.NeedsChoice -> _prompt.value = decision.prompt
                }
            }
        }
    }

    fun confirm(slot: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            evaluateMutex.withLock {
                preferredSim.confirm(slot)
                _prompt.value = null
            }
        }
    }
}
