package com.example.levelshoesapp.data.source.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.levelshoesapp.data.source.local.entity.CartEntity
import com.example.levelshoesapp.data.source.local.entity.ProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    // Paging query for all products
    @Query("SELECT * FROM products ORDER BY id ASC")
    fun getProductsPagingSource(): PagingSource<Int, ProductEntity>

    // Query to get all favorite products
    @Query("SELECT * FROM products WHERE isWished = 1")
    fun getWishList(): Flow<List<ProductEntity>>

    // Query to toggle favorite status
    @Query("UPDATE products SET isWished = :isFavorite WHERE id = :productId")
    suspend fun updateWishStatus(productId: Int, isFavorite: Boolean)

    // Insert products (replace on conflict)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    // Check if the table is empty
    @Query("SELECT COUNT(*) FROM products")
    suspend fun getCount(): Int

    // Get single product by ID
    @Query("SELECT * FROM products WHERE id = :productId")
    suspend fun getProductById(productId: Int): ProductEntity

    @Query("SELECT COUNT(*) FROM products")
    suspend fun getProductsCount(): Int

    // Cart
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToCart(cartItem: CartEntity)

    @Query("SELECT productId FROM cart")
    fun getCartProductIds(): Flow<List<Int>>
}