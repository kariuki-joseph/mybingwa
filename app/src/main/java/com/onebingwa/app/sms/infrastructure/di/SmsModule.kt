package com.onebingwa.app.sms.infrastructure.di

import com.onebingwa.app.commandcentre.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.sms.application.ports.inbound.SendSms
import com.onebingwa.app.sms.application.ports.outbound.SmsSender
import com.onebingwa.app.sms.application.service.SendSmsService
import com.onebingwa.app.sms.infrastructure.adapters.inbound.websocket.SendSmsCommandHandler
import com.onebingwa.app.sms.infrastructure.adapters.outbound.SmsManagerSmsSender
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SmsModule {

    @Binds
    @Singleton
    abstract fun bindSendSms(impl: SendSmsService): SendSms

    @Binds
    @Singleton
    abstract fun bindSmsSender(impl: SmsManagerSmsSender): SmsSender

    @Binds
    @IntoSet
    abstract fun bindSendSmsCommandHandler(
        handler: SendSmsCommandHandler,
    ): PrioritizedCommandHandler
}
