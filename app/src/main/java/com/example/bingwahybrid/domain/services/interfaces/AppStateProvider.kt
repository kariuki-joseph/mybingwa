package com.example.bingwahybrid.domain.services.interfaces

import com.example.bingwahybrid.domain.enums.AppState
import kotlinx.coroutines.flow.StateFlow

interface AppStateProvider {
    val appState: StateFlow<AppState>
}