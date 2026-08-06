package com.onebingwa.app.domain.app_lifecycle.interfaces

import com.onebingwa.app.domain.enums.AppState
import kotlinx.coroutines.flow.StateFlow

interface AppStateProvider {
    val appState: StateFlow<AppState>
}