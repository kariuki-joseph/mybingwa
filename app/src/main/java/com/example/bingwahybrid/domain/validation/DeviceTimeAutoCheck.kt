package com.example.bingwahybrid.domain.validation

import com.example.bingwahybrid.domain.model.AppStartupContext
import com.example.bingwahybrid.domain.utils.Responses

class DeviceTimeAutoCheck(next: AppStartupCheckHandler? = null) : AppStartupCheckHandler(next) {
    override fun validate(context: AppStartupContext) {
        if (!context.isAutoTimeEnabled) {
            throw Exception(Responses.AUTOMATIC_TIME_DISABLED)
        }
    }
}
