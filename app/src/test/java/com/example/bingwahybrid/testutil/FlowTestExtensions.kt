package com.example.bingwahybrid.testutil

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle

/**
 * Collects all emissions from a [Flow] after coroutines on the test scheduler have settled.
 */
@OptIn(ExperimentalCoroutinesApi::class)
suspend fun <T> Flow<T>.collectAfterIdle(
    scope: TestScope,
    block: suspend ReceiveTurbine<T>.() -> Unit,
) {
    scope.advanceUntilIdle()
    test(validate = block)
}
