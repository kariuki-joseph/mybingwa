package com.example.bingwahybrid.infrastructure.featureflags

import io.getunleash.android.Unleash
import io.getunleash.android.events.UnleashReadyListener
import io.getunleash.android.events.UnleashStateListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

internal fun Unleash.observeFeatureFlag(flagName: String): Flow<Boolean> = callbackFlow {
    val listener = object : UnleashStateListener, UnleashReadyListener {
        override fun onReady() {
            trySend(isEnabled(flagName))
        }

        override fun onStateChanged() {
            trySend(isEnabled(flagName))
        }
    }

    trySend(isEnabled(flagName))
    addUnleashEventListener(listener)

    awaitClose {
        removeUnleashEventListener(listener)
    }
}.distinctUntilChanged()
