package com.onebingwa.app.shell.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList

/**
 * Minimal stack-based navigator for the small top-level screen graph.
 *
 * ViewModels remain activity-scoped via [androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel]
 * (LocalViewModelStoreOwner = Activity).
 */
@Stable
class AppNavigator(
    initial: Screen = Screen.Splash,
) {
    private val _stack: SnapshotStateList<Screen> = mutableStateListOf(initial)

    val stack: List<Screen>
        get() = _stack

    val current: Screen
        get() = _stack.last()

    val canPop: Boolean
        get() = _stack.size > 1

    fun push(screen: Screen) {
        _stack.add(screen)
    }

    /** Replace the entire stack with a single destination (e.g. splash → main). */
    fun replaceAll(screen: Screen) {
        _stack.clear()
        _stack.add(screen)
    }

    fun pop(): Boolean {
        if (!canPop) return false
        _stack.removeAt(_stack.lastIndex)
        return true
    }
}

@Composable
fun rememberAppNavigator(start: Screen = Screen.Splash): AppNavigator {
    return remember { AppNavigator(start) }
}
