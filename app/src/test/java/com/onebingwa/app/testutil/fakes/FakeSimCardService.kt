package com.onebingwa.app.testutil.fakes

import com.onebingwa.app.sim.domain.AvailableSim
import com.onebingwa.app.sim.domain.SimCardService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeSimCardService(
    initial: List<AvailableSim> = emptyList(),
) : SimCardService {
    private val _sims = MutableStateFlow(initial)

    var sims: List<AvailableSim>
        get() = _sims.value
        set(value) {
            _sims.value = value
        }

    var canRead: Boolean = true

    override fun getAvailableSims(): List<AvailableSim> = if (canRead) _sims.value else emptyList()

    override fun canReadSubscriptions(): Boolean = canRead

    override fun observeAvailableSims(): Flow<List<AvailableSim>> = _sims.asStateFlow()
}
