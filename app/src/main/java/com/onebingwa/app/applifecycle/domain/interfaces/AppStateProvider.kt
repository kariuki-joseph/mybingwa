package com.onebingwa.app.applifecycle.domain.interfaces

import com.onebingwa.app.domain.enums.AppState
import kotlinx.coroutines.flow.StateFlow

interface AppStateProvider {
    val appState: StateFlow<AppState>
}