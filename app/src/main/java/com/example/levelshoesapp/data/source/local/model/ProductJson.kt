package com.example.levelshoesapp.data.source.local.model

import com.example.levelshoesapp.data.source.local.adapter.ImageUrlAdapter
import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName

data class ProductsWrapper(
    val products: List<ProductJson>,
    val pagination: PaginationJson
)

data class PaginationJson(
    val totalCount: Int,
    val page: Int,
    val size: Int
)

data class ProductJson(
    val badges: List<BadgeJson>,
    val name: String,
    val originalPrice: String,
    val salePrice: String,
    val brandName: String,
    @JsonAdapter(ImageUrlAdapter::class)
    @SerializedName("image", alternate = ["images"])
    val images: List<ProductImageJson> = emptyList(),
    val id: Int,
    val discountPercentage: String
)

data class BadgeJson(
    val text: String
)

data class ProductImageJson(
    val url: String,
    val height: Int,
    val width: Int,
    val gender: String?
)

