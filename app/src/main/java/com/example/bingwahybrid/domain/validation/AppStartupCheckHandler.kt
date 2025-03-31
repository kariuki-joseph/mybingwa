package com.example.bingwahybrid.domain.validation

import com.example.bingwahybrid.domain.model.AppStartupContext

abstract class AppStartupCheckHandler(private val next: AppStartupCheckHandler? = null) {
    fun handle(context: AppStartupContext) {
        validate(context)
        next?.handle(context)
    }

    protected abstract fun validate(context: AppStartupContext)
}
