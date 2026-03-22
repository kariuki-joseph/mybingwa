package com.example.bingwahybrid.domain.app_lifecycle.interfaces

import com.example.bingwahybrid.domain.enums.AppState
import kotlinx.coroutines.flow.StateFlow

interface AppStateProvider {
    val appState: StateFlow<AppState>
}