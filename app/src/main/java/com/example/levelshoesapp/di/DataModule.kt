package com.example.levelshoesapp.di

import com.example.levelshoesapp.data.source.local.adapter.ImageUrlAdapter
import com.example.levelshoesapp.data.source.local.model.ProductImageJson
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .registerTypeAdapter(
                object : TypeToken<List<ProductImageJson>>() {}.type,
                ImageUrlAdapter()
            )
            .create()
    }
}