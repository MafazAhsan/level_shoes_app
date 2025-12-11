package com.example.levelshoesapp.domain.usecases

import com.example.levelshoesapp.domain.model.Product
import com.example.levelshoesapp.domain.repository.ProductsRepository
import javax.inject.Inject


class GetProductDetailsUseCase @Inject constructor(
    private val repository: ProductsRepository
) {
    suspend operator fun invoke(productId: Int): Product {
        return repository.getProductById(productId)
    }
}