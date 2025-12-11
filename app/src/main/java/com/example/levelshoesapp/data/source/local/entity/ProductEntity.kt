package com.example.levelshoesapp.data.source.local.entity


import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.levelshoesapp.data.source.local.converter.StringListConverter

@Entity(tableName = "products")
@TypeConverters(StringListConverter::class)
data class ProductEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val originalPrice: String,
    val salePrice: String,
    val brandName: String,
    val discountPercentage: String,
    val imageUrls: List<String>,
    val badges: String,
    val page: Int,
    val isWished: Boolean = false
)