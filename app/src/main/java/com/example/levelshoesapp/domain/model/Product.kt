package com.example.levelshoesapp.domain.model

data class Product(
    val id: Int,
    val name: String,
    val originalPrice: String,
    val salePrice: String,
    val brandName: String,
    val discountPercentage: String,
    val imageUrls: List<String>,
    val badges: List<String>,
    val page: Int,
    val isWished: Boolean
)
