package com.example.bingwahybrid.data.di

import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WorkerEntryPoint {
    fun transactionRepository(): TransactionRepository
    fun prefsRepository(): PrefsRepository
}