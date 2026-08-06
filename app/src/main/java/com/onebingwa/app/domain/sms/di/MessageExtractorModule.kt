package com.onebingwa.app.domain.sms.di

import com.onebingwa.app.domain.sms.messageextractor.MpesaMessageExtractor
import com.onebingwa.app.domain.sms.messageextractor.MessageExtractor
import com.onebingwa.app.domain.sms.messageextractor.PayBillMessageExtractor
import com.onebingwa.app.domain.sms.messageextractor.SiteLinkMessageExtractor
import com.onebingwa.app.domain.sms.messageextractor.TillMessageExtractor
import com.onebingwa.app.domain.sms.messageextractor.UnmaskedTransactionMessageExtractor
import com.onebingwa.app.domain.sms.usecases.ExtractMessageDetailsUseCase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MessageExtractorModule {

    @Binds
    @Singleton
    @Named("mpesaMessageExtractor")
    abstract fun bindMpesaMessageExtractor(
        impl: MpesaMessageExtractor
    ): MessageExtractor


    @Binds
    @Singleton
    @Named("tillMessageExtractor")
    abstract fun bindTillMessageExtractor(
        impl: TillMessageExtractor
    ): MessageExtractor


    @Binds
    @Singleton
    @Named("siteLinkMessageExtractor")
    abstract fun bindSiteLinkMessageExtractor(
        impl: SiteLinkMessageExtractor
    ): MessageExtractor

    @Binds
    @Singleton
    @Named("payBillMessageExtractor")
    abstract fun bindPayBillMessageExtractor(
        impl: PayBillMessageExtractor
    ): MessageExtractor

    @Binds
    @Singleton
    @Named("unmaskedTransactionMessageExtractor")
    abstract fun bindUnmaskedTransactionMessageExtractor(
        impl: UnmaskedTransactionMessageExtractor
    ): MessageExtractor

    companion object {
        @Provides
        @Singleton
        fun provideExtractMessageDetailsUseCase(
            @Named("mpesaMessageExtractor") mpesaMessageExtractor: MessageExtractor,
            @Named("tillMessageExtractor") tillMessagesExtractor: MessageExtractor,
            @Named("payBillMessageExtractor") payBillMessageExtractor: MessageExtractor,
            @Named("siteLinkMessageExtractor") siteLinkMessageExtractor: MessageExtractor,
        ): ExtractMessageDetailsUseCase {
            return ExtractMessageDetailsUseCase(
                mpesaMessageExtractor = mpesaMessageExtractor,
                tillMessageExtractor = tillMessagesExtractor,
                payBillMessageExtractor = payBillMessageExtractor,
                siteLinkMessageExtractor = siteLinkMessageExtractor
            )
        }
    }
}