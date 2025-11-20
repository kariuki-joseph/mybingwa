package com.example.bingwahybrid.domain.validation

import javax.inject.Inject

class ValidationChainFactory @Inject constructor() {
    fun buildChain(): AppStartupCheckHandler? {
        // Build chain in reverse order (last handler has no next)
        var nextHandler: AppStartupCheckHandler? = null

        // Add handlers in reverse order - last handler in list is executed first
        // Currently only DeviceTimeAutoCheck, but easy to add more:
        // nextHandler = DeviceTimeAutoCheck(nextHandler)
        // nextHandler = AnotherHandler(nextHandler)
        // etc.

        nextHandler = DeviceTimeAutoCheck(nextHandler)

        return nextHandler
    }
}


