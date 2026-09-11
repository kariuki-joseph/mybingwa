package com.onebingwa.app.sim.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface SimCardService {
    fun getAvailableSims(): List<AvailableSim>

    fun canReadSubscriptions(): Boolean = true

    fun getSimForSlot(slot: Int): AvailableSim? =
        getAvailableSims().firstOrNull { it.slot == slot }

    fun observeAvailableSims(): Flow<List<AvailableSim>> = flow {
        emit(getAvailableSims())
    }
}
