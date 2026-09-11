package com.onebingwa.app.home.components

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.shell.theme.StatusRunning

private val PausedAmber = Color(0xFFF9A825)

fun AppState.controlStatusLabel(): String = when (this) {
    AppState.STATE_RUNNING -> "Running"
    AppState.STATE_PAUSED -> "Paused"
    AppState.STATE_STOPPED -> "Stopped"
}

/**
 * Circular power FAB (icon only).
 *
 * Gestures (safer action = tap):
 * - Tap: PAUSED → resume, STOPPED → start
 * - Long press: STOPPED → start; RUNNING / PAUSED → Pause|Stop or Resume|Stop modal
 * Long-press transitions vibrate when completed.
 *
 * Tip: blink via fill color — never Modifier.alpha on an elevated Surface
 * (that can paint a black crescent under the button).
 */
@Composable
fun PowerControl(
    appState: AppState,
    onShortPress: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val context = LocalContext.current
    val vibrate = remember(context) { { context.vibrateConfirm() } }
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    val infinite = rememberInfiniteTransition(label = "powerFabAnim")
    val bubble1 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bubble1",
    )
    val bubble2 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, delayMillis = 550, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bubble2",
    )
    val bubble3 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, delayMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bubble3",
    )
    val pauseBlink by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pauseBlink",
    )

    val containerColor = when (appState) {
        AppState.STATE_RUNNING -> StatusRunning
        AppState.STATE_PAUSED -> PausedAmber.copy(alpha = pauseBlink)
        AppState.STATE_STOPPED -> surfaceVariant
    }
    val contentColor = when (appState) {
        AppState.STATE_RUNNING -> Color.White
        AppState.STATE_PAUSED -> Color.White.copy(alpha = pauseBlink.coerceAtLeast(0.55f))
        AppState.STATE_STOPPED -> onSurfaceVariant
    }
    val label = appState.controlStatusLabel()

    Box(
        modifier = modifier.size(72.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (appState == AppState.STATE_RUNNING) {
            Canvas(modifier = Modifier.size(72.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                fun drawBubble(progress: Float) {
                    val radius = size.minDimension * (0.32f + 0.4f * progress)
                    drawCircle(
                        color = StatusRunning.copy(alpha = (1f - progress) * 0.4f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 2.5.dp.toPx()),
                    )
                }
                drawBubble(bubble1)
                drawBubble(bubble2)
                drawBubble(bubble3)
            }
        }

        Surface(
            modifier = Modifier
                .size(52.dp)
                .pointerInput(appState, enabled) {
                    if (!enabled) return@pointerInput
                    detectTapGestures(
                        onTap = {
                            if (appState == AppState.STATE_PAUSED ||
                                appState == AppState.STATE_STOPPED
                            ) {
                                onShortPress()
                            }
                        },
                        onLongPress = {
                            onLongPress()
                            vibrate()
                        },
                    )
                },
            shape = CircleShape,
            color = containerColor,
            contentColor = contentColor,
            // No elevation: translucent pause blink + Material shadow distort / crescent.
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.PowerSettingsNew,
                    contentDescription = label,
                )
            }
        }
    }
}

private fun Context.vibrateConfirm() {
    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        getSystemService(Vibrator::class.java)
    } ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE))
    } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(120)
    }
}
