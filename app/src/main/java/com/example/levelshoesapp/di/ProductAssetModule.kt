package com.example.levelshoesapp.di

import com.example.levelshoesapp.data.source.asset.ProductAssetDataSource
import com.example.levelshoesapp.data.source.asset.ProductAssetDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
abstract class ProductAssetModule {

    @Binds
    @Singleton
    @Suppress("unused")
    abstract fun bindProductAssetDataSource(
        impl: ProductAssetDataSourceImpl
    ): ProductAssetDataSource
}



