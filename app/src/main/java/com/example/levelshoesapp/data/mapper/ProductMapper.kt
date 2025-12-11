package com.example.levelshoesapp.data.mapper

import com.example.levelshoesapp.data.source.local.entity.ProductEntity
import com.example.levelshoesapp.data.source.local.model.ProductJson
import com.example.levelshoesapp.domain.model.Product

// Entity → Domain
fun ProductEntity.toDomain() = Product(
    id = id,
    name = name,
    originalPrice = originalPrice,
    salePrice = salePrice,
    brandName = brandName,
    discountPercentage = discountPercentage,
    imageUrls = imageUrls,
    badges = badges.split(","),
    page = page,
    isWished = isWished
)

// JSON → Entity
fun ProductJson.toEntity(page: Int) = ProductEntity(
    id = id,
    name = name,
    originalPrice = originalPrice,
    salePrice = salePrice,
    brandName = brandName,
    discountPercentage = discountPercentage,
    imageUrls = images.map { it.url },
    badges = badges.joinToString(",") { it.text },
    page = page,
    isWished = false
)