package com.example.levelshoesapp.domain.usecases

import com.example.levelshoesapp.domain.model.Product
import com.example.levelshoesapp.domain.repository.ProductsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFavoriteProductsUseCase @Inject constructor(
    private val repository: ProductsRepository
) {
    suspend operator fun invoke(): Flow<List<Product>> {
        return repository.getWishedProducts()
    }
}