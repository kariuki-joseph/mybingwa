package com.onebingwa.app.sms.infrastructure.di

import com.onebingwa.app.sms.domain.messageextractor.MpesaMessageExtractor
import com.onebingwa.app.sms.domain.messageextractor.MessageExtractor
import com.onebingwa.app.sms.domain.messageextractor.PayBillMessageExtractor
import com.onebingwa.app.sms.domain.messageextractor.TillMessageExtractor
import com.onebingwa.app.sms.domain.messageextractor.UnmaskedTransactionMessageExtractor
import com.onebingwa.app.sms.domain.usecases.ExtractMessageDetailsUseCase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

/** Hilt bindings for leftover on-device parsers. Backend ingest is the source of truth. */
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
        ): ExtractMessageDetailsUseCase {
            return ExtractMessageDetailsUseCase(
                mpesaMessageExtractor = mpesaMessageExtractor,
                tillMessageExtractor = tillMessagesExtractor,
                payBillMessageExtractor = payBillMessageExtractor,
            )
        }
    }
}
