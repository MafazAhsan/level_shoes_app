package com.example.levelshoesapp.domain.repository

import androidx.paging.PagingData
import com.example.levelshoesapp.domain.model.Product
import kotlinx.coroutines.flow.Flow

interface ProductsRepository {

    suspend fun initializeProductsIfEmpty() : Result<Unit>

    // Paginated product list
    fun getProducts(): Flow<PagingData<Product>>

    // Single product by ID
    suspend fun getProductById(productId: Int): Product

    // Wish list (non-paginated)
    suspend fun getWishedProducts(): Flow<List<Product>>

    // Update product wish status
    suspend fun updateWish(productId: Int, isWished: Boolean)

    // Get Cart Products Id
    fun getCartProductIds(): Flow<Set<Int>>

    // Add to Cart Functionality
    suspend fun addToCart(productId: Int)
}