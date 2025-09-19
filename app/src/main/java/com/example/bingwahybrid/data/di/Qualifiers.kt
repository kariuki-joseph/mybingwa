package com.example.bingwahybrid.data.di

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SuccessHandlers

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class FailureHandlers