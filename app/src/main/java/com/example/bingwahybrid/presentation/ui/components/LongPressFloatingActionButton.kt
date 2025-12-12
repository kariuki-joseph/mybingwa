package com.example.bingwahybrid.presentation.ui.components

import android.util.Log
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LongPressFloatingActionButton(
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Transparent,
    longPressDurationMs: Long = 1500L,
    onLongPressStart: (() -> Unit)? = null,
    shouldCancel: Boolean = false,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()

    var isPressed by remember { mutableStateOf(false) }
    var longPressJob by remember { mutableStateOf<Job?>(null) }
    var animationJob by remember { mutableStateOf<Job?>(null) }
    var hasLongPressed by remember { mutableStateOf(false) }

    val progressAnimatable = remember { Animatable(0f) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            hasLongPressed = false
            progressAnimatable.snapTo(0f)
            onLongPressStart?.invoke() // Call onLongPressStart when long press begins
            longPressJob = scope.launch {
                animationJob = launch {
                    progressAnimatable.animateTo(
                        1f,
                        tween(
                            durationMillis = longPressDurationMs.toInt(),
                            easing = LinearEasing
                        )
                    )
                }

                delay(longPressDurationMs)

                hasLongPressed = true
                onLongPress()
            }
        } else {
            animationJob?.cancel()
            longPressJob?.cancel()
            progressAnimatable.stop()
            progressAnimatable.snapTo(0f)
        }
    }

    // Cancel animation when shouldCancel is true
    LaunchedEffect(shouldCancel) {
        if (shouldCancel && isPressed) {
            Log.d("LongPressFAB", "Cancellation triggered")
            animationJob?.cancel()
            longPressJob?.cancel()
            progressAnimatable.stop()
            progressAnimatable.snapTo(0f)
            isPressed = false
        }
    }

    // Layout parameters
    val buttonSize = 56.dp
    val strokeWidth = 4.dp
    val cornerRadiusDp = 16.dp
    val ringPadding = 2.dp
    val ringColor = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier.size(buttonSize),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .size(buttonSize)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isPressed = true
                            val released = tryAwaitRelease()
                            isPressed = false
                            if (released && !hasLongPressed) {
                                onClick()
                            }
                        }
                    )
                }
                .border(
                    2.dp,
                    MaterialTheme.colorScheme.onPrimaryContainer,
                    RoundedCornerShape(cornerRadiusDp)
                ),
            color = containerColor,
            shape = RoundedCornerShape(cornerRadiusDp),
            shadowElevation = 0.dp,
            tonalElevation = 0.dp
        ) {
            Box(
                modifier = Modifier.size(buttonSize),
                contentAlignment = Alignment.Center
            ) {
                content()
            }
        }

        // --- Outer progress ring (drawn over FAB, visually outside) ---
        Canvas(modifier = Modifier.matchParentSize()) {
            val stroke = strokeWidth.toPx()
            val pad = ringPadding.toPx()
            val radius = cornerRadiusDp.toPx()

            val left = -pad + stroke / 2
            val top = -pad + stroke / 2
            val right = size.width + pad - stroke / 2
            val bottom = size.height + pad - stroke / 2

            val progress = progressAnimatable.value

            if (progress > 0f) {
                val path = Path().apply {
                    addRoundRect(
                        RoundRect(
                            left = left,
                            top = top,
                            right = right,
                            bottom = bottom,
                            cornerRadius = CornerRadius(radius, radius)
                        )
                    )
                }

                val measure = androidx.compose.ui.graphics.PathMeasure()
                measure.setPath(path, false)
                val length = measure.length

                drawPath(
                    path = path,
                    color = ringColor,
                    style = Stroke(
                        width = stroke,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(length * progress, length - (length * progress)),
                            0f
                        )
                    )
                )
            }
        }
    }
}