package com.example.levelshoesapp.data.source.asset

import com.example.levelshoesapp.data.source.local.entity.ProductEntity

interface ProductAssetDataSource {
    suspend fun loadProducts(): Result<List<ProductEntity>>
}