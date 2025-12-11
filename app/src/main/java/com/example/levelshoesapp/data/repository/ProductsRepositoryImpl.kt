package com.example.levelshoesapp.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.example.levelshoesapp.data.mapper.toDomain
import com.example.levelshoesapp.data.source.asset.ProductAssetDataSource
import com.example.levelshoesapp.data.source.local.dao.ProductDao
import com.example.levelshoesapp.data.source.local.entity.CartEntity
import com.example.levelshoesapp.domain.model.Product
import com.example.levelshoesapp.domain.repository.ProductsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import javax.inject.Inject


class ProductsRepositoryImpl @Inject constructor(
    private val assetDataSource: ProductAssetDataSource,
    private val productDao: ProductDao
) : ProductsRepository {

    private val initMutex = Mutex()

    override suspend fun initializeProductsIfEmpty(): Result<Unit> {
        return initMutex.withLock {
            try {
                val count = productDao.getProductsCount()
                if (count == 0) {
                    assetDataSource.loadProducts()
                        .onSuccess { products ->
                            productDao.insertProducts(products)
                        }
                        .onFailure { error ->
                            Timber.e(error, "Failed to load products from assets")
                            return@withLock Result.failure(error)
                        }
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Timber.e(e, "Failed to initialize products")
                Result.failure(e)
            }
        }
    }


    override fun getProducts(): Flow<PagingData<Product>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = true
            ),
            pagingSourceFactory = { productDao.getProductsPagingSource() }
        ).flow.map { pagingData ->
            pagingData.map { it.toDomain() }
        }
    }

    override suspend fun getProductById(productId: Int): Product {
        return productDao.getProductById(productId).toDomain()
    }

    override suspend fun getWishedProducts(): Flow<List<Product>> {
        return productDao.getWishList().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun updateWish(productId: Int, isWished: Boolean) {
        productDao.updateWishStatus(productId, isWished)
    }

    override fun getCartProductIds(): Flow<Set<Int>> {
        return productDao.getCartProductIds()
            .map { it.toSet() }

    }

    override suspend fun addToCart(productId: Int) {
        productDao.addToCart(
            CartEntity(productId = productId)
        )

    }
}
