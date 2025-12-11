package com.example.levelshoesapp.di

import android.content.Context
import androidx.room.Room
import com.example.levelshoesapp.data.source.local.dao.ProductDao
import com.example.levelshoesapp.data.source.local.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "levelshoes.db"
    ).fallbackToDestructiveMigration().build()

    @Provides
    @Singleton
    fun provideProductDao(database: AppDatabase): ProductDao =
        database.productDao()
}