package com.onebingwa.app.domain.engine.validation.di

import com.onebingwa.app.domain.engine.validation.AdvancedModeValidator
import com.onebingwa.app.domain.engine.validation.AutoTimeValidator
import com.onebingwa.app.domain.engine.validation.CustomerBlacklistValidator
import com.onebingwa.app.domain.engine.validation.TransactionSequenceValidator
import com.onebingwa.app.domain.engine.validation.OfferValidator
import com.onebingwa.app.domain.engine.validation.PermissionValidator
import com.onebingwa.app.domain.engine.validation.StatusValidator
import com.onebingwa.app.domain.engine.validation.SubscriptionValidator
import com.onebingwa.app.domain.engine.validation.TokenValidator
import com.onebingwa.app.domain.engine.validation.TransactionValidator
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
abstract class ValidatorModule {

    @Binds
    @IntoSet
    abstract fun bindStatusValidator(impl: StatusValidator): TransactionValidator

    @Binds
    @IntoSet
    abstract fun bindPermissionValidator(impl: PermissionValidator): TransactionValidator

    @Binds
    @IntoSet
    abstract fun bindSubscriptionValidator(impl: SubscriptionValidator): TransactionValidator

    @Binds
    @IntoSet
    abstract fun bindTokenValidator(impl: TokenValidator): TransactionValidator

    @Binds
    @IntoSet
    abstract fun bindCustomerBlacklistValidator(impl: CustomerBlacklistValidator): TransactionValidator

    @Binds
    @IntoSet
    abstract fun bindOfferValidator(impl: OfferValidator): TransactionValidator

    @Binds
    @IntoSet
    abstract fun bindTransactionSequenceValidator(impl: TransactionSequenceValidator): TransactionValidator

    @Binds
    @IntoSet
    abstract fun bindAdvancedModeValidator(impl: AdvancedModeValidator): TransactionValidator

    @Binds
    @IntoSet
    abstract fun bindAutoTimeValidator(impl: AutoTimeValidator): TransactionValidator
}