package com.onebingwa.app.kubelet.domain

import com.onebingwa.app.domain.enums.AppState

/** Observed app runtime on the device (Kubernetes-style status, not desired spec). */
enum class RunningState {
    RUNNING,
    PAUSED,
    STOPPED;

    companion object {
        fun fromAppState(state: AppState): RunningState = when (state) {
            AppState.STATE_RUNNING -> RUNNING
            AppState.STATE_PAUSED -> PAUSED
            AppState.STATE_STOPPED -> STOPPED
        }
    }
}
