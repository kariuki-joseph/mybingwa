package com.onebingwa.app.centrifugo.infrastructure.di

import com.onebingwa.app.centrifugo.domain.port.inbound.CentrifugoPort
import com.onebingwa.app.centrifugo.domain.port.outbound.ChannelIdentityPort
import com.onebingwa.app.centrifugo.domain.port.outbound.OfferRunPort
import com.onebingwa.app.centrifugo.domain.port.outbound.SendMoneyPort
import com.onebingwa.app.centrifugo.domain.port.outbound.TokenPort
import com.onebingwa.app.centrifugo.domain.port.outbound.UssdDialPort
import com.onebingwa.app.centrifugo.infrastructure.adapter.ApiTokenAdapter
import com.onebingwa.app.centrifugo.infrastructure.adapter.AuthChannelIdentityAdapter
import com.onebingwa.app.centrifugo.infrastructure.adapter.ClientAdapter
import com.onebingwa.app.centrifugo.infrastructure.adapter.DialUssdAdapter
import com.onebingwa.app.centrifugo.infrastructure.adapter.OfferRunAdapter
import com.onebingwa.app.centrifugo.infrastructure.adapter.SendMoneyAdapter
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CentrifugoModule {

    @Binds
    @Singleton
    abstract fun bindCentrifugoPort(impl: ClientAdapter): CentrifugoPort

    @Binds
    @Singleton
    abstract fun bindTokenPort(impl: ApiTokenAdapter): TokenPort

    @Binds
    @Singleton
    abstract fun bindChannelIdentityPort(impl: AuthChannelIdentityAdapter): ChannelIdentityPort

    @Binds
    @Singleton
    abstract fun bindUssdDialPort(impl: DialUssdAdapter): UssdDialPort

    @Binds
    @Singleton
    abstract fun bindOfferRunPort(impl: OfferRunAdapter): OfferRunPort

    @Binds
    @Singleton
    abstract fun bindSendMoneyPort(impl: SendMoneyAdapter): SendMoneyPort
}
