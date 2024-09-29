package com.example.bingwahybrid.di

import android.app.Application
import androidx.room.Room
import com.example.bingwahybrid.data.AppDatabase
import com.example.bingwahybrid.data.dao.OfferDao
import com.example.bingwahybrid.data.repository.OfferRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(app: Application) : AppDatabase {
        return Room.databaseBuilder(app, AppDatabase::class.java, "app_database")
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideOfferDao(db: AppDatabase): OfferDao {
        return db.offerDao()
    }

    @Provides
    @Singleton
    fun provideOfferRepository(offerDao: OfferDao): OfferRepository {
        return OfferRepository(offerDao)
    }
}