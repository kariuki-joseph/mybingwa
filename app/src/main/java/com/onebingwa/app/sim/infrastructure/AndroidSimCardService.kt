package com.onebingwa.app.sim.infrastructure

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import androidx.core.content.ContextCompat
import com.onebingwa.app.sim.domain.AvailableSim
import com.onebingwa.app.sim.domain.SimCardService
import com.onebingwa.app.sim.domain.SimDisplayNameResolver
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidSimCardService @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : SimCardService {

    override fun canReadSubscriptions(): Boolean = hasReadPhoneStatePermission()

    override fun getAvailableSims(): List<AvailableSim> {
        if (!canReadSubscriptions()) return emptyList()

        return try {
            val subscriptionManager = context.getSystemService(SubscriptionManager::class.java)
                ?: return emptyList()
            val subscriptions = subscriptionManager.activeSubscriptionInfoList.orEmpty()
            subscriptions
                .filter { it.simSlotIndex in 0..1 }
                .filterNot { it.isOpportunistic }
                .sortedBy { it.simSlotIndex }
                .map { it.toAvailableSim() }
        } catch (_: SecurityException) {
            emptyList()
        }
    }

    override fun observeAvailableSims(): Flow<List<AvailableSim>> = callbackFlow {
        trySend(getAvailableSims())
        val subscriptionManager = context.getSystemService(SubscriptionManager::class.java)
        if (subscriptionManager == null) {
            awaitClose { }
            return@callbackFlow
        }
        val listener = object : SubscriptionManager.OnSubscriptionsChangedListener() {
            override fun onSubscriptionsChanged() {
                trySend(getAvailableSims())
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            subscriptionManager.addOnSubscriptionsChangedListener({ it.run() }, listener)
        } else {
            @Suppress("DEPRECATION")
            subscriptionManager.addOnSubscriptionsChangedListener(listener)
        }
        awaitClose {
            subscriptionManager.removeOnSubscriptionsChangedListener(listener)
        }
    }.distinctUntilChanged()

    private fun hasReadPhoneStatePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE,
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun SubscriptionInfo.toAvailableSim(): AvailableSim {
        val slot = simSlotIndex + 1
        val carrier = carrierName?.toString()?.trim()?.takeIf { it.isNotEmpty() }
        return AvailableSim(
            slot = slot,
            subscriptionId = subscriptionId,
            displayName = SimDisplayNameResolver.resolve(
                slot = slot,
                displayName = displayName?.toString(),
                carrierName = carrier,
            ),
            carrierName = carrier,
            iccId = iccId?.trim()?.takeIf { it.isNotEmpty() },
        )
    }
}
